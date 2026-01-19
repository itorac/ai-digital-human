# transcribe.py
from faster_whisper import WhisperModel

# 配置
audio_file = r"D:\tts_output\abc.wav"
output_file = r"D:\tts_output\abc.txt"
model_size = "small"

# 加载模型（首次会自动下载）
print("Loading model...")
model = WhisperModel(model_size, device="cuda", compute_type="float16")

# 转录（强制中文）
print("Transcribing...")
segments, info = model.transcribe(audio_file, language="zh", beam_size=5)

# 合并文本
text = "".join(segment.text for segment in segments)
print("Result:", text)

# 保存
with open(output_file, "w", encoding="utf-8") as f:
    f.write(text)

print(f"✅ Saved to: {output_file}")