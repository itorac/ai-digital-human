# ai-digital-human说明

1.简介

```
 数字人服务
```

2.数字人作用

```


3.模块说明

```
```

4.命名规范

```
```

5.注意事项

```
http://127.0.0.1/tts/speak?text=%E4%BD%A0%E5%A5%BD

# 安装 edge-tts
conda create -n tts python=3.12 -y
conda activate tts
pip install edge-tts

pip show edge-tts



# 创建sadtalker环境
conda create -n sadtalker python=3.9

# 激活sadtalker环境
conda activate sadtalker

# 安装sadtalker需要的包
conda install pytorch torchvision torchaudio pytorch-cuda=12.1 -c pytorch -c nvidia

python -c "import torch; print(torch.cuda.is_available())"

SadTalker 对 MP3 支持不稳定，推荐转成 WAV：
方法：用 pydub 转换（在 sadtalker 环境中安装）
pip install pydub ffmpeg-python

pip install -r requirements.txt
conda activate sadtalker
cd SadTalker


pip freeze > requirements.txt

python inference.py ^
--driven_audio D:/tts_output/abc.mp3 ^
--source_image D:/tts_output/abc.jpg ^
--result_dir D:/tts_output ^
--still ^
--preprocess full


# cpu的版本
conda activate sadtalker
pip uninstall torch torchvision -y
pip install torch==1.11.0+cu113 torchvision==0.11.3+cu113 --extra-index-url https://download.pytorch.org/whl/cu113
pip install gfpgan basicsr  # 确保安装


pip uninstall torch torchvision torchaudio -y
pip install torch==1.11.0+cu113 torchvision==0.11.3+cu113 --extra-index-url https://download.pytorch.org/whl/cu113
pip install gfpgan==1.3.8 basicsr==1.4.2






# 创建Whisper环境
conda create -n asr python=3.10 -y
conda activate asr

# 安装 PyTorch（根据你的 CUDA）
conda install pytorch torchvision torchaudio pytorch-cuda=12.1 -c pytorch -c nvidia

python -c "import torch; print(torch.cuda.is_available())"

# 安装 Whisper
pip install openai-whisper

# 设置 Hugging Face 镜像（关键！）
set HF_ENDPOINT=https://hf-mirror.com  # Windows CMD
或
export HF_ENDPOINT=https://hf-mirror.com  # Linux/macOS

# 安装
pip install faster-whisper

也可以直接用
pip install faster-whisper
pip install faster-whisper[cli]

为什么用 faster-whisper 而不是 openai-whisper？
速度更快（支持 batch、量化）
中文断句更好
支持 device="cuda" 显式指定 GPU

conda activate asr
conda uninstall ffmpeg -y
conda install -c conda-forge ffmpeg -y

python -m whisper "D:\tts_output\abc.wav" --model small --language zh --output_dir D:\tts_output

python transcribe.py "input.wav" "output.txt"

faster-whisper "D:\tts_output\abc.wav" --model small --language zh --output_dir D:\tts_output

set KMP_DUPLICATE_LIB_OK=TRUE


# 安装Wav2Lip
# Ubuntu/Debian
sudo apt update && sudo apt install ffmpeg

# CentOS/RHEL
sudo yum install ffmpeg

# macOS (用 Homebrew)
brew install ffmpeg

# Windows：从 https://www.gyan.dev/ffmpeg/builds/ 下载并添加到 PATH

git clone https://github.com/Rudrabha/Wav2Lip.git
cd Wav2Lip




conda create -n wav2lip_api python=3.11 -y
conda activate wav2lip_api


# CUDA 11.8 示例
pip3 install torch torchvision torchaudio --index-url https://download.pytorch.org/whl/cu118


#cpu版本
pip3 install torch torchvision torchaudio --index-url https://download.pytorch.org/whl/cpu

pip install -r requirements.txt


pip install fastapi uvicorn python-multipart


conda activate wav2lip_api  # 激活你的环境
python wav2lip_service.py

python inference.py --checkpoint_path checkpoints/wav2lip.pth --face D:\tts_output\abc.jpg --audio D:\tts_output\abc.wav --outfile d:/tts_output/abc_output.mp4 --resize_factor 2 --pads 0 20 0 0

# 删除一个环境
conda deactivate
conda env remove -n wav2lip



# 新版本
conda create -n wav2lip_api python=3.11 -y
conda activate wav2lip_api
pip install fastapi uvicorn pydantic -i https://pypi.tuna.tsinghua.edu.cn/simple --trusted-host pypi.tuna.tsinghua.edu.cn
pip install fastapi uvicorn pydantic



```
```

# 接受官方 channels 服务条款

依次执行这三条命令：

conda tos accept --override-channels --channel https://repo.anaconda.com/pkgs/main
conda tos accept --override-channels --channel https://repo.anaconda.com/pkgs/r
conda tos accept --override-channels --channel https://repo.anaconda.com/pkgs/msys2


--override-channels 表示不管你本地 .condarc 怎么配置，都直接对这个官方 channel 接受条款

运行后不会有输出，如果命令报错，请确保你的 conda 已经激活并联网


# Real-ESRGAN

git clone https://github.com/xinntao/Real-ESRGAN.git
cd Real-ESRGAN
Install dependent packages

# Install basicsr - https://github.com/xinntao/BasicSR
# We use BasicSR for both training and inference
pip install basicsr
# facexlib and gfpgan are for face enhancement
pip install facexlib
pip install gfpgan
pip install -r requirements.txt
python setup.py develop

```