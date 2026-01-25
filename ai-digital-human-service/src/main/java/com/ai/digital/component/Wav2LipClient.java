package com.ai.digital.component;

import com.ai.digital.dto.tts.Wav2LipRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class Wav2LipClient {

    @Value("${wav2lip.service.url:http://localhost:8000}")
    private String wav2LipBaseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)      // 连接超时
            .writeTimeout(60, TimeUnit.SECONDS)       // 写入（上传）超时
            .readTimeout(60, TimeUnit.SECONDS)        // 读取（ASR 处理）超时
            .connectionPool(new ConnectionPool(5, 5, TimeUnit.MINUTES)) // 连接池
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public String generate(Wav2LipRequest options) throws Exception {
        String json = mapper.writeValueAsString(options);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(wav2LipBaseUrl + "/generate")
                .post(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Wav2Lip request failed: " + response.body());
            }
            return String.valueOf(response.body());
        }
    }
}