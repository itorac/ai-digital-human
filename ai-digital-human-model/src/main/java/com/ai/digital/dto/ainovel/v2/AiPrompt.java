package com.ai.digital.dto.ainovel.v2;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiPrompt {

    private Long promptId;   // 0 = 默认模板

    private String template;

}
