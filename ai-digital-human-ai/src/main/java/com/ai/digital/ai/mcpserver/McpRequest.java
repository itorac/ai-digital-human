package com.ai.digital.ai.mcpserver;

import lombok.Data;

import java.util.Map;

@Data
public class McpRequest {

    private String tool;

    private Map<String, Object> params;
}
