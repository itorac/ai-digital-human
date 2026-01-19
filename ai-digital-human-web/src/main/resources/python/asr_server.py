# asr_server.py
from fastapi import FastAPI, File, UploadFile
from fastapi.responses import JSONResponse
import tempfile
import os
from faster_whisper import WhisperModel

app = FastAPI()

# 加载模型（启动时加载一次）
print("Loading faster-whisper model...")
model = WhisperModel("small", device="cuda", compute_type="float16")

@app.post("/asr")
async def transcribe_audio(audio: UploadFile = File(...)):
    try:
        # 保存上传的音频到临时文件
        with tempfile.NamedTemporaryFile(delete=False, suffix=".wav") as tmp:
            tmp.write(await audio.read())
            tmp_path = tmp.name

        # 转录
        segments, _ = model.transcribe(tmp_path, language="zh")
        text = "".join(seg.text for seg in segments)

        # 清理临时文件
        os.unlink(tmp_path)

        return JSONResponse({"text": text})

    except Exception as e:
        return JSONResponse({"error": str(e)}, status_code=500)

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8001)