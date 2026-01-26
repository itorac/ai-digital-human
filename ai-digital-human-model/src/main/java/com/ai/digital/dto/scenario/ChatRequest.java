package com.ai.digital.dto.scenario;

import lombok.Data;

@Data
public class ChatRequest {

    private Long userId;

    private Long characterId;

    private Long scenarioId;

    private String message; // 用户输入

    private String voice;   // TTS 语音类型
}