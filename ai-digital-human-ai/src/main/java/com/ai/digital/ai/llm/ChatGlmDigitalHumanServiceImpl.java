package com.ai.digital.ai.llm;
import com.ai.digital.ai.dto.ZhipuChatRequest;
import com.ai.digital.ai.dto.ZhipuChatResponse;
import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.common.exception.AiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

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
            ZhipuChatRequest request = new ZhipuChatRequest(prompt);
            var response = restClient
                    .post()
                    .uri(apiUrl)
                    .body(request)
                    .retrieve()
                    .body(ZhipuChatResponse.class);

            if (response != null) {
                return response.getContent();
            }
            throw new AiException("Empty response from Zhipu API");
        } catch (Exception e) {
            throw new AiException("Failed to call Zhipu via Alibaba-style client: " + e.getMessage());
        }
    }

    @Override
    public String getProvider() {
        return "alibaba-chatglm";
    }
}