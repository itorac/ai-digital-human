package com.ai.digital.dto;

import com.ai.digital.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PromptMessage {

    private String role;   // system | user | assistant

    private String content;
}
