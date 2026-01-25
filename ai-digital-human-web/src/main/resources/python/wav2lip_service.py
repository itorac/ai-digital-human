# wav2lip_service.py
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
CHECKPOINT = os.path.join(WAV2LIP_DIR, "checkpoints", "wav2lip.pth")
DEFAULT_OUTPUT_DIR = os.path.join(WAV2LIP_DIR, "results")
os.makedirs(DEFAULT_OUTPUT_DIR, exist_ok=True)


# ===== 参数对象 =====
class Wav2LipOptions(BaseModel):
    facePath: str
    audioPath: str
    resizeFactor: int = 1
    fps: int = 25
    pads: str = "0 10 0 0"
    outName: str | None = None          # 文件名
    outputPath: str | None = None       # 输出目录，只是目录，不含文件名


# ===== FastAPI 接口 =====
@app.post("/generate")
def generate(opts: Wav2LipOptions):
    # 校验输入文件
    if not os.path.exists(opts.facePath):
        raise HTTPException(status_code=400, detail="Face file not found")
    if not os.path.exists(opts.audioPath):
        raise HTTPException(status_code=400, detail="Audio file not found")

    job_id = str(uuid.uuid4())

    # 确定输出目录
    out_dir = opts.outputPath or DEFAULT_OUTPUT_DIR
    os.makedirs(out_dir, exist_ok=True)

    # 确定输出文件完整路径
    output_name = opts.outName or f"{job_id}.mp4"
    output_path = os.path.join(out_dir, output_name)

    # mp3 -> wav
    audio_path = opts.audioPath
    if os.path.splitext(audio_path)[1].lower() != ".wav":
        wav_audio_path = os.path.join(out_dir, f"{job_id}_audio.wav")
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

        # 执行 Wav2Lip 推理
        result = subprocess.run(cmd, cwd=WAV2LIP_DIR, capture_output=True, text=True, timeout=600)
        if result.returncode != 0:
            raise HTTPException(status_code=500, detail=result.stderr)

        return {
            "job_id": job_id,
            "output": output_name,
            "output_path": output_path,
            "download_url": f"/download/{output_name}"
        }

    finally:
        # 清理中间转换的 wav 文件
        if audio_path != opts.audioPath and os.path.exists(audio_path):
            os.remove(audio_path)


@app.get("/download/{filename}")
def download(filename: str):
    # 尝试在默认目录和 results 目录查找
    file_path_default = os.path.join(DEFAULT_OUTPUT_DIR, filename)
    if os.path.exists(file_path_default):
        return FileResponse(file_path_default, media_type="video/mp4")

    raise HTTPException(status_code=404, detail="File not found")


# ===== Python 直接启动 =====
if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
