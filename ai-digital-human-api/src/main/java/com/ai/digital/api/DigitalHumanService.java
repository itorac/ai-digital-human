package com.ai.digital.api;

import reactor.core.publisher.Mono;

public interface DigitalHumanService {

    String generateResponse(String prompt);


    String getProvider();


    Mono<String> generate(String prompt);
}
