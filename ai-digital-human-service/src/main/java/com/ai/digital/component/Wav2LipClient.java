package com.ai.digital.component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
public class Wav2LipClient {

    @Value("${wav2lip.service.url:http://localhost:8000}")
    private String wav2LipBaseUrl;
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS) // Wav2Lip 可能较慢，设为 5 分钟
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用 Wav2Lip 服务生成唇形同步视频
     *
     * @param faceFile  人脸视频或图片（.mp4, .jpg, .png）
     * @param audioFile 音频文件（.wav, .mp3）
     * @return 生成视频的完整下载 URL，如 http://localhost:8000/download/xxx
     * @throws IOException 网络或 IO 异常
     */
    public String generateLipSync(MultipartFile faceFile, MultipartFile audioFile) throws IOException {
        if (faceFile == null || audioFile == null || faceFile.isEmpty() || audioFile.isEmpty()) {
            throw new IllegalArgumentException("Face and audio files must not be null or empty");
        }

        String url = wav2LipBaseUrl + "/generate";

        // 读取文件内容为 byte[]
        byte[] faceBytes = FileCopyUtils.copyToByteArray(faceFile.getInputStream());
        byte[] audioBytes = FileCopyUtils.copyToByteArray(audioFile.getInputStream());

        // 构建 multipart/form-data 请求体
        RequestBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("face", faceFile.getOriginalFilename(),
                        RequestBody.create(faceBytes, parseMediaType(faceFile.getContentType())))
                .addFormDataPart("audio", audioFile.getOriginalFilename(),
                        RequestBody.create(audioBytes, parseMediaType(audioFile.getContentType())))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new RuntimeException("Wav2Lip service error: HTTP " + response.code());
            }

            String responseBody = response.body().string();
            JsonNode jsonNode = objectMapper.readTree(responseBody);

            if (!jsonNode.has("video_url")) {
                throw new RuntimeException("Invalid response: missing 'video_url'. Response: " + responseBody);
            }

            String videoPath = jsonNode.get("video_url").asText();
            // 拼接完整 URL（假设 Python 服务返回的是相对路径如 "/download/xxx"）
            return wav2LipBaseUrl + videoPath;
        }
    }

    /**
     * 安全解析 MediaType，避免空指针或无效类型
     */
    private MediaType parseMediaType(String contentType) {
        if (contentType == null) {
            return MediaType.get("application/octet-stream");
        }
        switch (contentType.toLowerCase()) {
            case "image/jpeg":
                return MediaType.get("image/jpeg");
            case "image/png":
                return MediaType.get("image/png");
            case "video/mp4":
                return MediaType.get("video/mp4");
            case "audio/mpeg": // .mp3
                return MediaType.get("audio/mpeg");
            case "audio/wav":
                return MediaType.get("audio/wav");
            case "audio/x-wav":
                return MediaType.get("audio/wav");
            default:
                return MediaType.get("application/octet-stream");
        }
    }
}