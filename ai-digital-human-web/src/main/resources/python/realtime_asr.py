import whisper
import sounddevice as sd
import numpy as np
import queue
import sys

# ===== 配置 =====
MODEL_SIZE = "small"       # tiny, base, small, medium, large
LANGUAGE = "zh"            # 只识别中文
SAMPLERATE = 16000         # Whisper 推荐 16kHz
BUFFER_SECONDS = 10        # 最大缓存 10 秒音频，避免内存无限增长

audio_queue = queue.Queue()

# ===== 麦克风回调 =====
def callback(indata, frames, time, status):
    if status:
        print(status, file=sys.stderr)
    audio_queue.put(indata.copy())

# ===== 实时识别 =====
def recognize():
    model = whisper.load_model(MODEL_SIZE)
    audio_buffer = np.zeros((0,), dtype=np.float32)

    print("🎤 开始实时中文识别，按 Ctrl+C 停止")

    while True:
        try:
            data = audio_queue.get()
            data = data.flatten().astype(np.float32)
            audio_buffer = np.concatenate((audio_buffer, data))

            # 控制最大缓存长度
            if len(audio_buffer) > SAMPLERATE * BUFFER_SECONDS:
                audio_buffer = audio_buffer[-SAMPLERATE * BUFFER_SECONDS:]

            # 当检测到静音（简单方法：音量很低）或缓冲满时识别
            volume = np.abs(audio_buffer).mean()
            if volume > 0.001:  # 有声音再识别
                # Whisper 识别
                result = model.transcribe(audio_buffer, language=LANGUAGE, task="transcribe", fp16=False)
                text = result.get("text", "").strip()
                if text:
                    print("\r" + text)
                    audio_buffer = np.zeros((0,), dtype=np.float32)  # 清空缓冲，开始下一句

        except KeyboardInterrupt:
            print("\n停止识别")
            break
        except Exception as e:
            print(f"\n识别错误: {e}")

# ===== 主函数 =====
def main():
    try:
        with sd.InputStream(channels=1, samplerate=SAMPLERATE, blocksize=1024, callback=callback):
            recognize()
    except KeyboardInterrupt:
        print("\n退出程序")
    except Exception as e:
        print(f"音频流错误: {e}")

if __name__ == "__main__":
    main()