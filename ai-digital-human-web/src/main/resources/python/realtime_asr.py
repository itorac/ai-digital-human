# realtime_asr_whisper_live.py
import queue
import sys
import threading
import time
import numpy as np
import sounddevice as sd
import whisper
from opencc import OpenCC

# ================= 配置 =================
MODEL_NAME = "small"      # tiny/base/small/medium/large
DEVICE = "cuda"           # "cuda" 或 "cpu"
LANGUAGE = "zh"           # 中文

SAMPLE_RATE = 16000
CHUNK_DURATION = 0.3      # 每次读取 0.3 秒
CHUNK_SIZE = int(SAMPLE_RATE * CHUNK_DURATION)
SILENCE_THRESHOLD = 0.01  # 静音阈值
SILENCE_DURATION = 1.0    # 静音多长时间认定一句话结束（秒）

# ================= 初始化 =================
model = whisper.load_model(MODEL_NAME, device=DEVICE)
cc = OpenCC('t2s')  # 繁体 -> 简体
audio_queue = queue.Queue()
stop_flag = threading.Event()

# ================= 音频回调 =================
def audio_callback(indata, frames, time_info, status):
    if status:
        print(status, file=sys.stderr)
    audio_queue.put(indata.copy())

# ================= 静音检测 =================
def is_silent(audio_chunk):
    return np.abs(audio_chunk).mean() < SILENCE_THRESHOLD

# ================= 识别线程 =================
def recognize_thread():
    buffer = np.zeros((0,), dtype=np.float32)
    last_voice_time = time.time()
    partial_text = ""

    print("🎤 开始实时中文识别，按 Ctrl+C 停止\n")

    while not stop_flag.is_set():
        try:
            chunk = audio_queue.get(timeout=0.1)
            chunk = chunk.flatten()
            buffer = np.concatenate((buffer, chunk))

            if not is_silent(chunk):
                last_voice_time = time.time()

            # 静音结束且 buffer 有语音 -> 触发识别
            if (time.time() - last_voice_time > SILENCE_DURATION) and len(buffer) > 0:
                audio_input = buffer.copy()
                buffer = np.zeros((0,), dtype=np.float32)  # 清空 buffer

                try:
                    # Whisper 流式识别
                    result = model.transcribe(audio_input, language=LANGUAGE, fp16=False)
                    new_text = ""
                    for seg in result["segments"]:
                        text = seg["text"].strip()
                        text = cc.convert(text)
                        if text and "字幕by索兰娅" not in text:
                            new_text += text + " "
                    new_text = new_text.strip()
                    if new_text:
                        # 打印换行显示完整句子
                        print("\r" + new_text + " " * max(len(partial_text)-len(new_text),0))
                    partial_text = ""
                except Exception as e:
                    print("识别错误:", e, file=sys.stderr)

        except queue.Empty:
            continue

# ================= 主函数 =================
def main():
    try:
        with sd.InputStream(samplerate=SAMPLE_RATE, channels=1, callback=audio_callback):
            thread = threading.Thread(target=recognize_thread, daemon=True)
            thread.start()
            while True:
                time.sleep(0.1)  # 主线程不做处理，Ctrl+C 停止
    except KeyboardInterrupt:
        print("\n停止识别")
        stop_flag.set()
    except Exception as e:
        print("录音错误:", e)

if __name__ == "__main__":
    main()
