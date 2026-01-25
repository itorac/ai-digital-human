import os
import requests
from tqdm import tqdm

# ------------------------------
# 配置
# ------------------------------
CHECKPOINT_DIR = "checkpoints"
CHECKPOINT_FILE = "wav2lip_gan.pth"

# 官方 GitHub 提供的直链（这里用 Google Drive 或者其他可用链接）
# 下面示例用的是 GitHub releases 下载链接，你也可以换成百度网盘或你能访问的链接
DOWNLOAD_URL = "https://github.com/Rudrabha/Wav2Lip/releases/download/v0.1/wav2lip_gan.pth"

# ------------------------------
# 创建目录
# ------------------------------
os.makedirs(CHECKPOINT_DIR, exist_ok=True)
checkpoint_path = os.path.join(CHECKPOINT_DIR, CHECKPOINT_FILE)

# ------------------------------
# 下载文件
# ------------------------------
if os.path.exists(checkpoint_path):
    print(f"{CHECKPOINT_FILE} 已经存在，跳过下载")
else:
    print(f"开始下载 {CHECKPOINT_FILE} ...")
    response = requests.get(DOWNLOAD_URL, stream=True)
    total_size = int(response.headers.get('content-length', 0))
    block_size = 1024  # 1 KB

    with open(checkpoint_path, 'wb') as file, tqdm(
        desc=CHECKPOINT_FILE,
        total=total_size,
        unit='iB',
        unit_scale=True
    ) as bar:
        for data in response.iter_content(block_size):
            file.write(data)
            bar.update(len(data))

    print(f"下载完成：{checkpoint_path}")

print("现在可以直接运行 Wav2Lip 了！")
