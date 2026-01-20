@echo off
chcp 65001 >nul
setlocal

:: =============== 配置区（按需修改）===============
set CONDA_ENV=tts
set SADTALKER_DIR=D:\workspace\llm\SadTalker
set AVATAR_IMAGE=D:\tts_output\abc.jpg
set TEXT=你好，我是由 SadTalker 和 Edge TTS 驱动的数字人！今天是 %date%。
set VOICE=zh-CN-XiaoxiaoNeural
set OUTPUT_DIR=D:\tts_output
:: ==============================================

:: 创建输出目录
if not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"

:: 临时音频文件
set AUDIO_FILE=%OUTPUT_DIR%\temp_audio.wav
set VIDEO_FILE=%OUTPUT_DIR%\talking_head.mp4

:: 激活 Conda 环境并执行
call conda activate %CONDA_ENV%

echo [1/3] 正在生成语音...
python -m edge_tts --text "%TEXT%" --voice %VOICE% --write-media "%AUDIO_FILE%"

if errorlevel 1 (
    echo ❌ 语音生成失败！
    pause
    exit /b 1
)

echo [2/3] 正在生成 talking head 视频...
cd /d "%SADTALKER_DIR%"
python inference.py ^
  --driven_audio "%AUDIO_FILE%" ^
  --source_image "%AVATAR_IMAGE%" ^
  --result_dir "%OUTPUT_DIR%" ^
  --still ^
  --preprocess full ^
  --fps 25

if errorlevel 1 (
    echo ❌ 视频生成失败！
    pause
    exit /b 1
)

:: 删除临时音频（可选）
del "%AUDIO_FILE%"

echo [3/3] 生成完成！视频保存在：%OUTPUT_DIR%
explorer "%OUTPUT_DIR%"

pause