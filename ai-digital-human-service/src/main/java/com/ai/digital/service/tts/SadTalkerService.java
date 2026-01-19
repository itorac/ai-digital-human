package com.ai.digital.service.tts;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.concurrent.CompletableFuture;

@Service
public class SadTalkerService {

    private static final String PYTHON_SCRIPT = "D:/workspace/llm/SadTalker/run_sadtalker.py";
    private static final String CONDA_ENV = "sadtalker"; // 你的 conda 环境名

    @Async // 异步执行，不阻塞 HTTP 请求
    public CompletableFuture<String> generateVideo(String text, String imagePath, String outputVideoPath) {
        try {
            // 构建命令：激活 conda 环境 + 运行脚本
            ProcessBuilder pb = new ProcessBuilder(
                    "cmd.exe", "/c",
                    "conda activate " + CONDA_ENV + " && python " + PYTHON_SCRIPT +
                            " --text \"" + text + "\"" +
                            " --image \"" + imagePath + "\"" +
                            " --output \"" + outputVideoPath + "\""
            );

            pb.directory(new File("D:/workspace/llm/SadTalker")); // 设置工作目录
            Process process = pb.start();

            // 等待完成
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new RuntimeException("SadTalker failed");
            }

            return CompletableFuture.completedFuture(outputVideoPath);
        } catch (Exception e) {
            throw new RuntimeException("Video generation error", e);
        }
    }
}