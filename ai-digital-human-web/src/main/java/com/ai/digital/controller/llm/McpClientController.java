package com.ai.digital.controller.llm;

import com.ai.digital.ai.mcpclient.McpAiClient;
import com.ai.digital.ai.mcpclient.McpClient;
import com.ai.digital.ai.mcpserver.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/agent")
public class McpClientController {

    @Autowired
    private  McpClient mcpClient;

    @Autowired
    private McpAiClient mcpAiClient;

    @GetMapping("/callSimple")
    public Object run(@RequestParam String topic) {
        // 模拟 Agent 决策
        return mcpClient.callSimpleTool(
                "create_video",
                Map.of(
                        "topic", topic,
                        "duration", 60
                )
        );
    }

    @GetMapping("/call")
    public Object callTool(@RequestParam String topic) {
        // 模拟 Agent 决策
        return mcpClient.callTool(
                "create_video",
                Map.of(
                        "topic", topic,
                        "duration", 60
                )
        );
    }

    /**
     * mcp客户端
     * @return
     *  返回Object
     */
    @GetMapping("/demo")
    public Object demo() {
        // 1. 列出工具
        Object tools = mcpClient.listTools();

        // 2. 调用 create_video 工具
        Object video = mcpClient.callTool("create_video", Map.of(
                "topic", "育儿",
                "duration", 60
        ));

        // 3. 列出资源
        Object resources = mcpClient.listResources();

        // 4. 读取视频列表资源
        Object videoList = mcpClient.readResource("video://list");

        return Map.of(
                "tools", tools,
                "videoCall", video,
                "resources", resources,
                "videoList", videoList
        );
    }

    @GetMapping("/ai")
    public Object aiChat(@RequestParam String topic){
        try {
            return mcpAiClient.handleUserRequest(topic);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
