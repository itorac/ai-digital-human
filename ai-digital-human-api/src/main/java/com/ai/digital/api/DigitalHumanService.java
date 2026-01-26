package com.ai.digital.api;

import com.ai.digital.dto.PromptMessage;
import reactor.core.publisher.Mono;

import java.util.List;

public interface DigitalHumanService {

    String generateResponse(String prompt);

    // 新接口（推荐）
    String generateResponse(List<PromptMessage> messages);


    String getProvider();


    Mono<String> generate(String prompt);


    /**
     * 返回 embedding 向量（JSON 数组字符串）
     */
    String embedding(String text);
}
