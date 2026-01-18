package com.ai.digital.ai.mcpserver;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JsonRpcError {

    private int code;

    private String message;

    private Object data;
}