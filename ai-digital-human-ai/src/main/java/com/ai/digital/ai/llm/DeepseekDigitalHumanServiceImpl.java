package com.ai.digital.ai.llm;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.dto.PromptMessage;
import com.ai.digital.common.exception.AiException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
@ConditionalOnProperty(name = "ai.provider", havingValue = "deepseek")
public class DeepseekDigitalHumanServiceImpl implements DigitalHumanService {

    @Value("${spring.ai.openai.base-url:https://api.deepseek.com/v1}")
    private String apiUrl;

    @Value("${spring.ai.openai.api-key:sk-726cf35d3e2946f2a3e2c2f78080eb0e}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model:deepseek-chat}")
    private String model;


    private final OkHttpClient client;

    public DeepseekDigitalHumanServiceImpl() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .callTimeout(120, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    public String generateResponse(String prompt) {
        try {
            return callDeepseekApi(prompt);
        } catch (IOException e) {
            log.error("DeepSeek API call failed", e);
            throw new RuntimeException("Failed to call DeepSeek: " + e.getMessage(), e);
        }
    }

    @Override
    public String generateResponse(List<PromptMessage> messages) {
        // 1️⃣ 构建消息列表
        JSONArray messagesJsonArray = new JSONArray();
        for (PromptMessage message : messages) {
            JSONObject messageJson = new JSONObject();
            // 根据消息的角色决定是 "user" 还是 "assistant"
            String role = "";
            if ("user".equalsIgnoreCase(message.getRole())) {
                role = "user";
            } else if ("assistant".equalsIgnoreCase(message.getRole())) {
                role = "assistant";
            }
            // 组织消息
            messageJson.put("role", role);
            messageJson.put("content", message.getContent());
            // 添加到消息数组
            messagesJsonArray.add(messageJson);
        }
        // 2️⃣ 调用 DeepSeek API 获取响应
        try {
            return callDeepseekApi(messagesJsonArray.toJSONString());
        } catch (IOException e) {
            log.error("DeepSeek API call failed", e);
            throw new RuntimeException("Failed to call DeepSeek: " + e.getMessage(), e);
        }
    }


    @Override
    public Mono<String> generate(String prompt) {
        return Mono.fromCallable(() -> callDeepseekApi(prompt))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(e -> new AiException("Failed to generate with DeepSeek: " + e.getMessage(), e));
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

    private String callDeepseekApi(String prompt) throws IOException {
        JSONObject requestJson = new JSONObject();
        requestJson.put("model", model);
        requestJson.put("messages", new Object[]{
                new JSONObject() {{
                    put("role", "user");
                    put("content", prompt);
                }}
        });
        requestJson.put("max_tokens", 1024);
        requestJson.put("stream", false);
        RequestBody body = RequestBody.create(
                requestJson.toString(),
                MediaType.get("application/json; charset=utf-8")
        );
        Request request = new Request.Builder()
                .url(apiUrl + "/chat/completions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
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
            String respBody = response.body().string();
            JSONObject respJson = JSON.parseObject(respBody);
            return respJson.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
        }
    }


    @Override
    public String getProvider() {
        return "deepseek";
    }

}