# asr_advanced.py
import os
import tempfile
import requests
from typing import Union

class ASRSegment:
    """每一段语音识别结果"""
    def __init__(self, start: float, end: float, text: str):
        self.start = start
        self.end = end
        self.text = text

    def to_dict(self):
        return {"start": self.start, "end": self.end, "text": self.text}


def transcribe(
    audio_input: Union[str, bytes],
    model_size: str = "small",
    use_gpu: bool = True,
    return_segments: bool = True
):
    """
    自动 ASR，支持本地文件、URL 或 bytes 流。

    参数:
        audio_input: 本地路径 / URL / bytes
        model_size: 模型大小 ["tiny","base","small","medium","large"]
        use_gpu: 是否使用 GPU（faster-whisper）
        return_segments: 是否返回带时间戳的分段结果

    返回:
        dict:
            text: 全部识别文本
            segments: [{'start':, 'end':, 'text':}, ...]（可选）
    """
    # 处理输入：如果是 URL 或 bytes，写入临时文件
    temp_file = None
    if isinstance(audio_input, bytes):
        temp_file = tempfile.NamedTemporaryFile(suffix=".wav", delete=False)
        temp_file.write(audio_input)
        temp_file.close()
        audio_path = temp_file.name
    elif isinstance(audio_input, str) and (audio_input.startswith("http://") or audio_input.startswith("https://")):
        resp = requests.get(audio_input)
        resp.raise_for_status()
        temp_file = tempfile.NamedTemporaryFile(suffix=".wav", delete=False)
        temp_file.write(resp.content)
        temp_file.close()
        audio_path = temp_file.name
    else:
        audio_path = audio_input
        if not os.path.exists(audio_path):
            raise FileNotFoundError(f"Audio file not found: {audio_path}")

    try:
        # 尝试 faster-whisper
        try:
            from faster_whisper import WhisperModel
            device = "cuda" if use_gpu else "cpu"
            model = WhisperModel(model_size, device=device)
            segments_gen, info = model.transcribe(audio_path)
            text = " ".join([seg.text for seg in segments_gen])
            segments_list = [ASRSegment(seg.start, seg.end, seg.text).to_dict() for seg in segments_gen]
        except ImportError:
            print("faster-whisper not found, fallback to openai-whisper...")
            import whisper
            model = whisper.load_model(model_size)
            result = model.transcribe(audio_path)
            text = result["text"]
            segments_list = [{"start": s["start"], "end": s["end"], "text": s["text"]} for s in result.get("segments", [])]

        return {"text": text, "segments": segments_list if return_segments else None}

    finally:
        if temp_file is not None and os.path.exists(temp_file.name):
            os.remove(temp_file.name)
