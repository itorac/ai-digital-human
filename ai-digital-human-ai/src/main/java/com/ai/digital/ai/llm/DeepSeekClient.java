package com.ai.digital.ai.llm;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekClient {


    @Value("${spring.ai.openai.base-url:https://api.deepseek.com/v1}")
    private String apiUrl;

    @Value("${spring.ai.openai.api-key:sk-726cf35d3e2946f2a3e2c2f78080eb0e}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model:deepseek-chat}")
    private String model;


    private final OkHttpClient client;

    public DeepSeekClient() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .callTimeout(120, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    public String callLLM(String prompt) throws IOException {

        // 构建请求 JSON
        JSONObject requestJson = new JSONObject();
        requestJson.put("model", model);
        requestJson.put("messages", new Object[]{
                new JSONObject() {{
                    put("role", "user");
                    put("content", prompt);
                }}
        });
        requestJson.put("max_tokens", 500);
        requestJson.put("stream", false);


        RequestBody body = RequestBody.create(
                requestJson.toString(),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer "+apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response.code() + " : " + response.body().string());
            }
            if(response.body()!=null) {
                String respBody = response.body().string();
                JSONObject respJson = JSON.parseObject(respBody);

                // DeepSeek chat 返回 choices[0].message.content
                return respJson.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");
            }
            return null;
        }
    }


    public static void main(String[] args) throws IOException {
        DeepSeekClient client = new DeepSeekClient();
        String prompt = "帮我写一个育儿短视频标题";
        String result = client.callLLM(prompt);
        log.info("DeepSeek 返回:{}" , result);
    }


}