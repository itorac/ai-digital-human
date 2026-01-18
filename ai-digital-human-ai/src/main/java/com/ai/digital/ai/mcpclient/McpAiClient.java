package com.ai.digital.ai.mcpclient;

import com.ai.digital.ai.llm.DeepSeekClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class McpAiClient {

    private final McpClient mcpClient;

    private final DeepSeekClient deepSeekClient;

    public Map<String,Object> handleUserRequest(String userInput) throws IOException {

        // 1️⃣ 准备 prompt 给 LLM

        String prompt = "你是短视频助手。\n" +
                "用户输入: \"" + userInput + "\"\n" +
                "MCP 工具: " + JSON.toJSONString(mcpClient.listTools()) + "\n" +
                "MCP 资源: " + JSON.toJSONString(mcpClient.listResources()) + "\n" +
                "请返回 JSON 数组，每个元素包含: action(tool/resource), name, arguments。";

        // 2️⃣ 调用 DeepSeek LLM 获取决策
        String llmOutput = deepSeekClient.callLLM(prompt);
        log.info("llmOutput---->:{}",llmOutput);
        if(llmOutput==null){
            log.warn("llmOutput is null");
            return Maps.newHashMap();
        }
        // 3️⃣ 解析 LLM JSON 输出
        List<Map> actions = JSON.parseArray(llmOutput, Map.class);

        Map<String,Object> results = new LinkedHashMap<>();

        // 4️⃣ 根据 LLM 决策调用 MCP
        for(Map action : actions){
            String type = (String) action.get("action");
            String name = (String) action.get("name");
            Map<String,Object> arguments = (Map<String,Object>) action.getOrDefault("arguments", Map.of());

            Object result;
            if("tool".equals(type)){
                result = mcpClient.callTool(name, arguments);
            } else if("resource".equals(type)){
                result = mcpClient.readResource(name);
            } else {
                continue;
            }
            results.put(name, result);
        }

        return Map.of(
                "llmDecision", actions,
                "mcpResults", results
        );
    }
}