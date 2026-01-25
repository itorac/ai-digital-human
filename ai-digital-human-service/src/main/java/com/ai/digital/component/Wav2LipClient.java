package com.ai.digital.component;

import com.ai.digital.dto.tts.Wav2LipRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class Wav2LipClient {

    @Value("${wav2lip.service.url:http://localhost:8000}")
    private String wav2LipBaseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)      // 连接超时
            .writeTimeout(60, TimeUnit.SECONDS)       // 写入（上传）超时
            .readTimeout(60, TimeUnit.SECONDS)        // 读取（ASR 处理）超时
            .connectionPool(new ConnectionPool(5, 5, TimeUnit.MINUTES)) // 连接池
            .build();

    private final ObjectMapper mapper = new ObjectMapper();


    public Map<String, Object> generate(Object data) throws IOException {
        String json = mapper.writeValueAsString(data);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(wav2LipBaseUrl + "/generate")
                .post(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            String respBody = response.body().string();
            return mapper.readValue(respBody, Map.class);
        }
    }
}