package com.ai.digital.api;

import reactor.core.publisher.Mono;

public interface DigitalHumanService {

    String generateResponse(String prompt);


    String getProvider();


    Mono<String> generate(String prompt);


    /**
     * 返回 embedding 向量（JSON 数组字符串）
     */
    String embedding(String text);
}
