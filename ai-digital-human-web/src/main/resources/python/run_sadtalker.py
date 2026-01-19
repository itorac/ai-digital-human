# run_sadtalker.py
import os
import sys
import argparse
import subprocess

def run_sadtalker(input_text, ref_image, output_video, tts_voice="zh-CN-XiaoxiaoNeural"):
    """
    调用 SadTalker 生成视频
    :param input_text: 输入文本（中文）
    :param ref_image: 参考人脸图片路径（.jpg/.png）
    :param output_video: 输出视频路径（.mp4）
    :param tts_voice: Edge-TTS 语音角色
    """
    cmd = [
        sys.executable, "-m", "sadtalker",
        "--input_text", input_text,
        "--ref_image", ref_image,
        "--output_dir", os.path.dirname(output_video),
        "--tts_voice", tts_voice,
        "--batch_size", "2",
        "--size", "256"
    ]

    # 如果你的启动方式是 .bat，可改用：
    # cmd = ["cmd.exe", "/c", "inference.bat", input_text, ref_image, output_video]

    result = subprocess.run(cmd, capture_output=True, text=True, cwd=".")
    if result.returncode != 0:
        raise RuntimeError(f"SadTalker failed: {result.stderr}")

    # 重命名生成的视频为指定文件名（SadTalker 默认用时间戳命名）
    import glob
    latest_mp4 = max(glob.glob(os.path.join(os.path.dirname(output_video), "*.mp4")), key=os.path.getctime)
    os.rename(latest_mp4, output_video)

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--text", required=True)
    parser.add_argument("--image", required=True)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()

    run_sadtalker(args.text, args.image, args.output)