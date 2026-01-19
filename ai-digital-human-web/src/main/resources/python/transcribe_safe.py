import librosa
from faster_whisper import WhisperModel

# 1. 用 librosa 加载音频（不依赖 ffmpeg）
audio, _ = librosa.load("D:/tts_output/abc.wav", sr=16000)

# 2. 转录
model = WhisperModel("small", device="cuda", compute_type="float16")
segments, _ = model.transcribe(audio, language="zh")

text = "".join(seg.text for seg in segments)
print(text)

# 3. 保存
with open("D:/asr_output/abc.txt", "w", encoding="utf-8") as f:
    f.write(text)