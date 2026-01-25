from asr_advanced import transcribe
import os
os.environ["HF_HUB_DISABLE_SYMLINKS_WARNING"] = "1"  # 禁用 symlink 警告
os.environ["KMP_DUPLICATE_LIB_OK"] = "TRUE"
# 本地文件
result = transcribe("D:/tts_output/abc.wav", model_size="small", use_gpu=True)
print("全文:", result["text"])
print("分段:", result["segments"])

# URL 音频
# result = transcribe("https://example.com/audio.mp3")

# bytes 音频
# with open("D:/tts_output/abc.wav", "rb") as f:
#     data = f.read()
# result = transcribe(data)