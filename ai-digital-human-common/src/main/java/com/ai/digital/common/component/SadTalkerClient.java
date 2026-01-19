package com.ai.digital.common.component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class SadTalkerClient {

    private final OkHttpClient httpClient;
    private static final String SADTALKER_URL = "http://localhost:8002/generate-video";

    public SadTalkerClient() {
        this.httpClient = new OkHttpClient.Builder()
                .writeTimeout(60, TimeUnit.SECONDS)   // 上传图片
                .readTimeout(120, TimeUnit.SECONDS)   // 生成视频可能较慢
                .build();
    }

    public String generateVideo(String text, MultipartFile imageFile) {
        try {
            // 构建 multipart 请求
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("text", text)
                    .addFormDataPart("image", imageFile.getOriginalFilename(),
                            RequestBody.create(
                                    imageFile.getBytes(),
                                    MediaType.parse("image/jpeg") // 或 image/png
                            ))
                    .build();

            Request request = new Request.Builder()
                    .url(SADTALKER_URL)
                    .post(requestBody)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new RuntimeException("SadTalker service error: " + response.code());
                }

                // 解析 JSON: {"video_url": "/videos/xxx.mp4"}
                String responseBody = response.body().string();
                ObjectMapper mapper = new ObjectMapper();
                JsonNode json = mapper.readTree(responseBody);

                if (json.has("video_url")) {
                    return "http://localhost:8002" + json.get("video_url").asText();
                } else {
                    throw new RuntimeException("Unexpected response: " + responseBody);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate video", e);
        }
    }
}