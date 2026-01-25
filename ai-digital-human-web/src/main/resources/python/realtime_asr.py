import os
import sounddevice as sd
import numpy as np
from faster_whisper import WhisperModel

os.environ["KMP_DUPLICATE_LIB_OK"] = "TRUE"

# ================= 1️⃣ 环境配置 =================
os.environ["HF_HUB_DISABLE_SYMLINKS_WARNING"] = "1"  # 禁用 symlink 警告
# os.environ["HF_TOKEN"] = "你的huggingface token"  # 可选，加快模型下载

model = WhisperModel("small", device="cuda")  # 可以换 "large-v2" 或 "medium" 高精度模型

def recognize_stream(samplerate=16000, blocksize=1024):
    print("🎤 开始实时识别，按 Ctrl+C 停止")

    def callback(indata, frames, time, status):
        if status:
            print(status, flush=True)
        audio = indata[:, 0]  # 单声道
        segments = model.transcribe(
                    audio,
                    language="zh",  # 中文 + 英文混合
                    beam_size=5,
                    word_timestamps=False
                )
        for segment in segments:
            print("\r" + segment.text, end="", flush=True)

    with sd.InputStream(samplerate=samplerate, channels=1, blocksize=blocksize, callback=callback):
        import time
        while True:
            time.sleep(0.1)

if __name__ == "__main__":
    recognize_stream()
