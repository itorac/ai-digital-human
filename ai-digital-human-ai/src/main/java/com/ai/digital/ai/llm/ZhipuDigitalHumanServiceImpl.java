package com.ai.digital.ai.llm;
import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.common.exception.AiException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "zhipu")
public class ZhipuDigitalHumanServiceImpl implements DigitalHumanService {

    @Value("${zhipu.api-key}")
    String apiKey;

    @Value("${zhipu.api-url}")
    String apiUrl;

    @Override
    public String generateResponse(String prompt) {
        OkHttpClient client = new OkHttpClient().newBuilder().connectTimeout(60, TimeUnit.SECONDS)  // 连接超时：15秒
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(120, TimeUnit.SECONDS)
                .callTimeout(120, TimeUnit.SECONDS).build();

        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(
                mediaType,
                "{ \"model\": \"glm-4.7\", \"messages\": [{\"role\": \"user\", \"content\": \"" + prompt + "\"}] }"
        );
        Request request = new Request.Builder()
                .url(apiUrl)
                .post(body)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            if (response.body() != null) {
                return response.body().string();
            } else {
                return null;
            }
        } catch (IOException e) {
            throw new AiException("Failed to call Zhipu via Spring ai zhipu client: " + e.getMessage());
        }
    }

    @Override
    public String getProvider() {
        return "zhipu-glm";
    }
}