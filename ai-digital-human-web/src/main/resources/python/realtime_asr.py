# realtime_mic_asr.py
import os
import queue
import sounddevice as sd
import numpy as np
from faster_whisper import WhisperModel

os.environ["KMP_DUPLICATE_LIB_OK"] = "TRUE"

# ================= 1️⃣ 环境配置 =================
os.environ["HF_HUB_DISABLE_SYMLINKS_WARNING"] = "1"  # 禁用 symlink 警告
# os.environ["HF_TOKEN"] = "你的huggingface token"  # 可选，加快模型下载


# ================= 2️⃣ 模型初始化 =================
model_size = "small"  # tiny / small / medium / large-v2
device = "cuda"        # "cuda" 如果有GPU,cpu或者cuda
model = WhisperModel(model_size, device=device)

# ================= 3️⃣ 音频流设置 =================
samplerate = 16000    # Whisper 推荐采样率
blocksize = 1024      # 每次读取的帧数
q = queue.Queue()     # 用于线程安全地缓存音频块

def audio_callback(indata, frames, time, status):
    """sounddevice 回调，将音频数据放入队列"""
    if status:
        print(status)
    # 转成 float32, Whisper 接受 float32 单声道
    q.put(indata[:, 0].copy())

# ================= 4️⃣ 实时识别 =================
def recognize_stream():
    buffer = np.zeros(0, dtype=np.float32)

    with sd.InputStream(
        channels=1,
        samplerate=samplerate,
        blocksize=blocksize,
        callback=audio_callback
    ):
        print("🎤 开始实时识别，按 Ctrl+C 停止")
        try:
            while True:
                # 获取队列中的音频块
                while not q.empty():
                    data = q.get()
                    buffer = np.concatenate((buffer, data))

                # 当音频长度足够时进行识别
                if len(buffer) > samplerate * 2:  # 2秒一块
                    segments, _ = model.transcribe(
                        buffer,
                        language="zh",  # 中文+英文自动识别
                        beam_size=5,
                        vad_filter=True
                    )
                    # 输出最新识别结果
                    if segments:
                        print("\r" + segments[-1].text, end="")

                    buffer = np.zeros(0, dtype=np.float32)

        except KeyboardInterrupt:
            print("\n🛑 停止识别")

if __name__ == "__main__":
    recognize_stream()