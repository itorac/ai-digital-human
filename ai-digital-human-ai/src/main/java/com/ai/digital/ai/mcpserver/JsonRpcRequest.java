package com.ai.digital.ai.mcpserver;

import lombok.Data;

@Data
public class JsonRpcRequest {

    private String jsonrpc = "2.0"; // 固定 "2.0"

    private String id;

    private String method;

    private Object params;
}
