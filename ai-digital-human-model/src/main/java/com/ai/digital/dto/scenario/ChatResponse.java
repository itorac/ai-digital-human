package com.ai.digital.dto.scenario;

import lombok.Data;

@Data
public class ChatResponse {

    private String text;        // AI 回复文本

    private String audioBase64; // TTS 语音 base64

}