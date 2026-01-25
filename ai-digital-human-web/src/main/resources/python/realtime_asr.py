import whisper
import sounddevice as sd
import numpy as np
import queue
import threading
import sys

# ===== 配置 =====
MODEL_SIZE = "small"  # tiny, base, small, medium, large
LANGUAGE = "zh"       # 中文
SAMPLERATE = 16000    # Whisper 推荐 16kHz
BLOCKSIZE = 1024      # 每次采样帧数

audio_queue = queue.Queue()

# ===== 麦克风回调 =====
def callback(indata, frames, time, status):
    if status:
        print(status, file=sys.stderr)
    audio_queue.put(indata.copy())

# ===== 实时识别线程 =====
def recognize():
    model = whisper.load_model(MODEL_SIZE)
    buffer = np.zeros((0,), dtype=np.float32)

    print("🎤 开始实时中文识别，按 Ctrl+C 停止")

    while True:
        try:
            data = audio_queue.get()
            data = data.flatten().astype(np.float32)
            buffer = np.concatenate((buffer, data))

            # 每 1 秒识别一次
            if len(buffer) >= SAMPLERATE:
                audio_input = buffer[:SAMPLERATE]
                buffer = buffer[SAMPLERATE:]

                result = model.transcribe(audio_input, language=LANGUAGE, fp16=False)
                text = result.get("text", "").strip()
                if text:
                    print("\r" + text, end="", flush=True)
        except KeyboardInterrupt:
            print("\n停止识别")
            break
        except Exception as e:
            print(f"\n识别错误: {e}")

# ===== 主函数 =====
def main():
    try:
        with sd.InputStream(channels=1, samplerate=SAMPLERATE, blocksize=BLOCKSIZE, callback=callback):
            recognize()
    except KeyboardInterrupt:
        print("\n退出程序")
    except Exception as e:
        print(f"音频流错误: {e}")

if __name__ == "__main__":
    main()