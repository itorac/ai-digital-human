package com.ai.digital.ai.mcpserver;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class McpResource {

    private String name;

    private String description;

    private Map<String,Object> schema; // JSON Schema 描述
}
