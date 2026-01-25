package com.ai.digital.dto.tts;

import lombok.Data;

@Data
public class TtsRequest {

    private String title;

    private String text;

    private String voice;
}
