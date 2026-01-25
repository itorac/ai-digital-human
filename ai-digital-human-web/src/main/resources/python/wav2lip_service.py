# wav2lip_service_run.py
import os
import uuid
import subprocess
from fastapi import FastAPI, HTTPException
from fastapi.responses import FileResponse
from pydantic import BaseModel
import uvicorn  # 内置 uvicorn 调用

app = FastAPI(title="Wav2Lip Service (Path + JSON Params)")

# ===== 配置 =====
WAV2LIP_DIR = r"D:\workspace\llm\Wav2Lip"
CHECKPOINT = os.path.join(WAV2LIP_DIR, "checkpoints", "wav2lip_gan.pth")
DEFAULT_OUTPUT_DIR = os.path.join(WAV2LIP_DIR, "results")
os.makedirs(DEFAULT_OUTPUT_DIR, exist_ok=True)


# ===== 参数对象 =====
class Wav2LipOptions(BaseModel):
    facePath: str
    audioPath: str
    resizeFactor: int = 1
    fps: int = 25
    pads: str = "0 10 0 0"
    outName: str | None = None         # 输出文件名，可选
    outputPath: str | None = None      # 输出完整路径，可选


# ===== FastAPI 接口 =====
@app.post("/generate")
def generate(opts: Wav2LipOptions):
    if not os.path.exists(opts.facePath):
        raise HTTPException(status_code=400, detail="Face file not found")
    if not os.path.exists(opts.audioPath):
        raise HTTPException(status_code=400, detail="Audio file not found")

    job_id = str(uuid.uuid4())

    # 输出文件路径
    if opts.outputPath:
        # 用户指定完整路径
        output_path = opts.outputPath
        output_dir = os.path.dirname(output_path)
        os.makedirs(output_dir, exist_ok=True)
        output_name = os.path.basename(output_path)
    else:
        # 默认保存到 results 文件夹
        output_name = opts.outName or f"{job_id}.mp4"
        output_path = os.path.join(DEFAULT_OUTPUT_DIR, output_name)

    # mp3 -> wav
    audio_path = opts.audioPath
    if os.path.splitext(audio_path)[1].lower() != ".wav":
        wav_audio_path = os.path.join(DEFAULT_OUTPUT_DIR, f"{job_id}_audio.wav")
        subprocess.run(["ffmpeg", "-y", "-i", audio_path, wav_audio_path], check=True)
        audio_path = wav_audio_path

    try:
        cmd = [
            "python", "inference.py",
            "--checkpoint_path", CHECKPOINT,
            "--face", opts.facePath,
            "--audio", audio_path,
            "--outfile", output_path,
            "--resize_factor", str(opts.resizeFactor),
            "--fps", str(opts.fps),
            "--pads"
        ] + opts.pads.split(" ")

        result = subprocess.run(cmd, cwd=WAV2LIP_DIR, capture_output=True, text=True, timeout=300)
        if result.returncode != 0:
            raise HTTPException(status_code=500, detail=result.stderr)

        return {
            "job_id": job_id,
            "output": output_name,
            "output_path": output_path,
            "download_url": f"/download/{output_name}"
        }

    finally:
        if audio_path != opts.audioPath and os.path.exists(audio_path):
            os.remove(audio_path)


@app.get("/download/{filename}")
def download(filename: str):
    file_path = os.path.join(DEFAULT_OUTPUT_DIR, filename)
    if not os.path.exists(file_path):
        raise HTTPException(status_code=404, detail="File not found")
    return FileResponse(file_path, media_type="video/mp4")


# ===== Python 直接启动 =====
if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)