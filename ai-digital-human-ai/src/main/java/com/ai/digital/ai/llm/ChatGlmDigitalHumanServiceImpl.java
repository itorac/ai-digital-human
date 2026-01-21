package com.ai.digital.ai.llm;

import com.ai.digital.ai.dto.ZhipuChatRequest;
import com.ai.digital.ai.dto.ZhipuChatResponse;
import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.common.exception.AiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "alibaba")
public class ChatGlmDigitalHumanServiceImpl implements DigitalHumanService {

    @Value("${zhipu.api-url}")
    String apiUrl;

    private final RestClient restClient;

    public ChatGlmDigitalHumanServiceImpl(@Value("${zhipu.api-key}") String apiKey) {
        this.restClient = RestClient.builder()
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }


    @Override
    public String generateResponse(String prompt) {
        try {
            return callZhipuApi(prompt);
        } catch (Exception e) {
            throw new AiException("Failed to call Zhipu via Alibaba-style client: " + e.getMessage(), e);
        }
    }

    @Override
    public Mono<String> generate(String prompt) {
        return Mono.fromCallable(() -> callZhipuApi(prompt))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(e -> new AiException("Failed to call Zhipu via RestClient: " + e.getMessage(), e));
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


    private String callZhipuApi(String prompt) {
        ZhipuChatRequest request = new ZhipuChatRequest(prompt);
        ZhipuChatResponse response = restClient
                .post()
                .uri(apiUrl)
                .body(request)
                .retrieve()
                .body(ZhipuChatResponse.class);

        if (response == null || response.getContent() == null) {
            throw new AiException("Empty response from Zhipu API");
        }
        return response.getContent();
    }


    @Override
    public String getProvider() {
        return "alibaba-chatglm";
    }
}