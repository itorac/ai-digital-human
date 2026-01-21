package com.ai.digital.ai.llm;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.common.exception.AiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "zhipu")
public class ZhipuDigitalHumanServiceImpl implements DigitalHumanService {

    @Value("${zhipu.api-key}")
    String apiKey;

    @Value("${zhipu.api-url}")
    String apiUrl;


    private final OkHttpClient okHttpClient;

    public ZhipuDigitalHumanServiceImpl() {
        this.okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .callTimeout(120, TimeUnit.SECONDS)
                .build();
    }

    private String callZhipuApi(String prompt) throws IOException {
        MediaType mediaType = MediaType.get("application/json; charset=utf-8");
        String jsonBody = String.format(
                "{\"model\":\"glm-4.7\",\"messages\":[{\"role\":\"user\",\"content\":\"%s\"}]}",
                escapeJson(prompt)
        );
        RequestBody body = RequestBody.create(jsonBody, mediaType);
        Request request = new Request.Builder()
                .url(apiUrl)
                .post(body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response response = okHttpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMsg = "HTTP " + response.code();
                if (response.body() != null) {
                    errorMsg += ": " + response.body().string();
                }
                throw new IOException(errorMsg);
            }

            if (response.body() == null) {
                throw new IOException("Empty response body");
            }

            String responseBody = response.body().string();
            return extractContentFromJson(responseBody); // 👈 统一提取 content
        }
    }

    private static String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String extractContentFromJson(String json) {
        try {
            int start = json.indexOf("\"content\":\"");
            if (start == -1) {
                throw new IOException("Unable to find 'content' in response: " + json);
            }
            start += "\"content\":\"".length();
            int end = json.indexOf("\"", start);
            if (end == -1) {
                throw new IOException("Malformed JSON content field");
            }
            String escaped = json.substring(start, end);
            return escaped.replace("\\\"", "\"")
                    .replace("\\n", "\n")
                    .replace("\\\\", "\\");
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Zhipu response", e);
        }
    }

    @Override
    public String generateResponse(String prompt) {
        try {
            return callZhipuApi(prompt);
        } catch (IOException e) {
            throw new AiException("Failed to call Zhipu (sync): " + e.getMessage(), e);
        }
    }

    @Override
    public Mono<String> generate(String prompt) {
        return Mono.fromCallable(() -> callZhipuApi(prompt))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(e -> new AiException("Failed to call Zhipu (async): " + e.getMessage(), e));
    }

    @Override
    public String embedding(String text) {
        List<Float> vector = new ArrayList<>();
        for (int i = 0; i < 128; i++) {
            vector.add((float) Math.random());
        }
        return toJson(vector);
    }

    private String toJson(List<Float> vector) {
        try {
            return new ObjectMapper().writeValueAsString(vector);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public String getProvider() {
        return "zhipu-glm";
    }
}