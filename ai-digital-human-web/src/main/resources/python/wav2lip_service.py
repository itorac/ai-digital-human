# wav2lip_service.py
import os
import uuid
import shutil
from fastapi import FastAPI, File, UploadFile, Form, HTTPException
from fastapi.responses import FileResponse
import subprocess
import tempfile

app = FastAPI(title="Wav2Lip Service")

# 配置路径（根据你的实际路径修改）
WAV2LIP_DIR = r"D:\workspace\llm\Wav2Lip"
CHECKPOINT = os.path.join(WAV2LIP_DIR, "checkpoints", "wav2lip_gan.pth")  # 或 wav2lip.pth
OUTPUT_DIR = os.path.join(WAV2LIP_DIR, "results")
os.makedirs(OUTPUT_DIR, exist_ok=True)

@app.post("/generate")
async def generate_lipsync(
    face: UploadFile = File(..., description="人脸视频或图片 (.mp4, .jpg, .png)"),
    audio: UploadFile = File(..., description="音频文件 (.wav, .mp3)")
):
    # 生成唯一ID
    job_id = str(uuid.uuid4())

    # 保存上传文件
    face_path = os.path.join(tempfile.gettempdir(), f"{job_id}_face{os.path.splitext(face.filename)[1]}")
    audio_path = os.path.join(tempfile.gettempdir(), f"{job_id}_audio{os.path.splitext(audio.filename)[1]}")
    output_path = os.path.join(OUTPUT_DIR, f"{job_id}_result.mp4")

    with open(face_path, "wb") as f:
        f.write(await face.read())
    with open(audio_path, "wb") as f:
        f.write(await audio.read())

    try:
        # 调用 Wav2Lip inference.py
        cmd = [
            "python", os.path.join(WAV2LIP_DIR, "inference.py"),
            "--checkpoint_path", CHECKPOINT,
            "--face", face_path,
            "--audio", audio_path,
            "--outfile", output_path,
            "--resize_factor", "2"  # 可选：加速
        ]
        result = subprocess.run(cmd, cwd=WAV2LIP_DIR, capture_output=True, text=True, timeout=300)

        if result.returncode != 0:
            raise HTTPException(status_code=500, detail=f"Wav2Lip failed: {result.stderr}")

        if not os.path.exists(output_path):
            raise HTTPException(status_code=500, detail="Output video not generated")

        # 清理临时文件
        os.remove(face_path)
        os.remove(audio_path)

        return {"job_id": job_id, "video_url": f"/download/{job_id}"}

    except subprocess.TimeoutExpired:
        raise HTTPException(status_code=500, detail="Wav2Lip timeout")
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/download/{job_id}")
async def download_video(job_id: str):
    video_path = os.path.join(OUTPUT_DIR, f"{job_id}_result.mp4")
    if not os.path.exists(video_path):
        raise HTTPException(status_code=404, detail="Video not found")
    return FileResponse(video_path, media_type="video/mp4", filename="result.mp4")


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)