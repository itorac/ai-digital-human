# realtime_chinese_asr.py
import queue
import sys
import threading
import numpy as np
import sounddevice as sd
import whisper

# ===== 配置 =====
SAMPLE_RATE = 16000          # Whisper 推荐采样率
CHUNK_DURATION = 0.5         # 每个音频块秒数
CHUNK_SIZE = int(SAMPLE_RATE * CHUNK_DURATION)

# ===== 队列存储录音数据 =====
q = queue.Queue()

# ===== Whisper 模型加载 =====
print("正在加载模型...")
model = whisper.load_model("small")  # 可以换 tiny/base/small/medium/large
print("模型加载完成，开始实时识别")

# ===== 音频回调函数 =====
def audio_callback(indata, frames, time, status):
    if status:
        print(status, file=sys.stderr)
    q.put(indata.copy())

# ===== 实时识别线程 =====
def recognize_stream():
    audio_buffer = np.zeros((0,), dtype=np.float32)

    try:
        while True:
            # 从队列中获取音频
            chunk = q.get()
            chunk = chunk.flatten()
            audio_buffer = np.concatenate((audio_buffer, chunk))

            # 滑动窗口识别
            if len(audio_buffer) >= CHUNK_SIZE:
                # 取最后一块音频识别
                segment = audio_buffer[-CHUNK_SIZE:]

                # Whisper 识别中文
                result = model.transcribe(segment, language="zh", fp16=False)

                # 输出识别结果
                text = result["text"].strip()
                if text:
                    print(text, end="", flush=True)

                # 清理 buffer，保留未识别的部分
                audio_buffer = audio_buffer[-CHUNK_SIZE//2:]
    except KeyboardInterrupt:
        print("\n停止识别")

# ===== 主函数 =====
if __name__ == "__main__":
    # 创建识别线程
    threading.Thread(target=recognize_stream, daemon=True).start()

    # 打开麦克风
    with sd.InputStream(channels=1, samplerate=SAMPLE_RATE,
                        callback=audio_callback, blocksize=CHUNK_SIZE):
        print("🎤 开始实时中文识别，按 Ctrl+C 停止")
        try:
            while True:
                sd.sleep(1000)
        except KeyboardInterrupt:
            print("\n退出程序")
