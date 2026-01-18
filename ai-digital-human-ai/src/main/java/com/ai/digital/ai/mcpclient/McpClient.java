package com.ai.digital.ai.mcpclient;

import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class McpClient {


    private final WebClient webClient = WebClient.create("http://localhost");



    public Map<?,?> callSimpleTool(String tool, Map<String, Object> params) {
        return webClient.post()
                .uri("/mcp/call")
                .bodyValue(Map.of(
                        "tool", tool,
                        "params", params
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }


    // -----------------------
    // 1️⃣ tools.list
    // -----------------------
    public Object listTools() {
        Map<String,Object> params=new HashMap<>();
        params.put("name","create_video");
        params.put("arguments",Map.of("topic","育儿","duration",60));
        return call("tools.list", params);
    }

    // -----------------------
    // 2️⃣ tools.call
    // -----------------------
    public Object callTool(String name, Map<String, Object> arguments) {
        Map<String,Object> params=new HashMap<>();
        params.put("name",name);
        params.put("arguments",arguments);
        return call("tools.call", params);
    }

    // -----------------------
    // 3️⃣ resources.list
    // -----------------------
    public Object listResources() {
        return call("resources.list", null);
    }

    // -----------------------
    // 4️⃣ resources.read
    // -----------------------
    public Object readResource(String resourceName) {
        Map<String,Object> params=new HashMap<>();
        params.put("name",resourceName);
        return call("resources.read", params);
    }

    // -----------------------
    // 核心调用方法（JSON-RPC）
    // -----------------------
    // -----------------------
    // Core calling method (JSON-RPC)
    // -----------------------
    private Object call(String method, Object params) {
        try {
            Map<String,Object> request = new HashMap<>();
            request.put("jsonrpc","2.0");
            request.put("id", UUID.randomUUID().toString());
            request.put("method", method);
            request.put("params", params);
            Map response = webClient.post()
                    .uri("/mcp")
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) {
                throw new RuntimeException("JSON-RPC response is null");
            }

            if (response.containsKey("error") && response.get("error") != null) {
                log.error("JSON-RPC error response: {}", JSON.toJSONString(response.get("error")));
                throw new RuntimeException("JSON-RPC call failed: " + response.get("error"));
            }

            return response.get("result");
        } catch (Exception e) {
            log.error("Error calling JSON-RPC method: " + method, e);
            throw new RuntimeException("Failed to call method: " + method, e);
        }
    }


}
