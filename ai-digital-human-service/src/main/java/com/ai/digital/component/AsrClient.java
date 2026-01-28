package com.ai.digital.component;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class AsrClient {

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private static final String ASR_URL = "http://localhost:8001/asr";

    public AsrClient() {
        // 配置 OkHttp 客户端（生产级参数）
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)      // 连接超时
                .writeTimeout(60, TimeUnit.SECONDS)       // 写入（上传）超时
                .readTimeout(60, TimeUnit.SECONDS)        // 读取（ASR 处理）超时
                .connectionPool(new ConnectionPool(5, 5, TimeUnit.MINUTES)) // 连接池
                .build();

        this.objectMapper = new ObjectMapper();
    }

    public String transcribe(MultipartFile audioFile) {
        try {
            // 构建 multipart 请求体
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("audio", audioFile.getOriginalFilename(),
                            RequestBody.create(
                                    audioFile.getBytes(),
                                    MediaType.get("audio/wav") // 根据实际类型调整
                            ))
                    .build();

            // 构建请求
            Request request = new Request.Builder()
                    .url(ASR_URL)
                    .post(requestBody)
                    .build();

            // 执行请求
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new RuntimeException("ASR service returned: " + response.code());
                }

                // 解析 JSON 响应
                assert response.body() != null;
                String responseBody = response.body().string();
                JsonNode jsonNode = objectMapper.readTree(responseBody);

                if (jsonNode.has("text")) {
                    return jsonNode.get("text").asText();
                } else if (jsonNode.has("error")) {
                    throw new RuntimeException("ASR error: " + jsonNode.get("error").asText());
                } else {
                    throw new RuntimeException("Unexpected ASR response: " + responseBody);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Network error during ASR transcription", e);
        } catch (Exception e) {
            throw new RuntimeException("ASR transcription failed", e);
        }
    }

    // 异步方法（带 @Async）
    @Async("taskExecutor") // 指定使用上面的线程池
    public CompletableFuture<String> transcribeAsync(MultipartFile audio) {
        try {
            String result = transcribe(audio); // 调用同步方法
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            // 异常也要包装成 CompletableFuture
            CompletableFuture<String> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }
}