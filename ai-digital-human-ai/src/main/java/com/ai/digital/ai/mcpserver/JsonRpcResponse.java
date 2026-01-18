package com.ai.digital.ai.mcpserver;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JsonRpcResponse {


    private String jsonrpc = "2.0";

    private String id;

    private Object result;

    private JsonRpcError error;
}
