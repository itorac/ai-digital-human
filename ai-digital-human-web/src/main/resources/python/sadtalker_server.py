# sadtalker_server.py
import os
import uuid
import tempfile
from fastapi import FastAPI, File, UploadFile, Form
from fastapi.responses import FileResponse, JSONResponse
import subprocess
import sys

app = FastAPI()

# 配置路径（根据你的实际路径修改）
SADTALKER_DIR = "D:/workspace/llm/SadTalker"
OUTPUT_DIR = "D:/workspace/llm/sadtalker_output"

os.makedirs(OUTPUT_DIR, exist_ok=True)

@app.post("/generate-video")
async def generate_video(
    text: str = Form(...),
    image: UploadFile = File(...)
):
    try:
        # 保存上传的人脸图片
        image_ext = os.path.splitext(image.filename)[1].lower()
        if image_ext not in [".jpg", ".jpeg", ".png"]:
            return JSONResponse({"error": "Only JPG/PNG allowed"}, status_code=400)

        image_id = str(uuid.uuid4())
        image_path = os.path.join(OUTPUT_DIR, f"{image_id}{image_ext}")
        with open(image_path, "wb") as f:
            f.write(await image.read())

        # 输出视频路径（SadTalker 默认生成 .mp4）
        output_video = os.path.join(OUTPUT_DIR, f"{image_id}.mp4")

        # 构建命令（根据你的启动方式调整）
        cmd = [
            sys.executable, "-m", "sadtalker",
            "--input_text", text,
            "--ref_image", image_path,
            "--output_dir", OUTPUT_DIR,
            "--tts_voice", "zh-CN-XiaoxiaoNeural",
            "--size", "256",
            "--batch_size", "2"
        ]

        # 执行 SadTalker
        result = subprocess.run(
            cmd,
            cwd=SADTALKER_DIR,
            capture_output=True,
            text=True
        )

        if result.returncode != 0:
            return JSONResponse({
                "error": "SadTalker failed",
                "stderr": result.stderr
            }, status_code=500)

        # 查找最新生成的视频（SadTalker 用时间戳命名）
        import glob
        mp4_files = glob.glob(os.path.join(OUTPUT_DIR, "*.mp4"))
        latest_video = max(mp4_files, key=os.path.getctime)

        # 重命名为固定名（可选）
        final_video = os.path.join(OUTPUT_DIR, f"{image_id}_final.mp4")
        os.rename(latest_video, final_video)

        # 返回视频下载路径（相对路径或 URL）
        return JSONResponse({
            "video_url": f"/videos/{os.path.basename(final_video)}"
        })

    except Exception as e:
        return JSONResponse({"error": str(e)}, status_code=500)

# 提供视频下载
@app.get("/videos/{filename}")
async def get_video(filename: str):
    video_path = os.path.join(OUTPUT_DIR, filename)
    if os.path.exists(video_path):
        return FileResponse(video_path, media_type="video/mp4")
    return JSONResponse({"error": "Video not found"}, status_code=404)

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8002)