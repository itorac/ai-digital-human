package com.ai.digital.controller.llm;
import com.ai.digital.ai.mcpserver.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/mcp")
public class McpServerController {

    /**
     * 测试
     * @param request
     *  参数
     * @return
     *   返回Object
     */
    @PostMapping("/call")
    public Object callMcpTool(@RequestBody McpRequest request) {
        log.info("MCP call: {}", request);
        if ("create_video".equals(request.getTool())) {
            return Map.of(
                    "videoId", UUID.randomUUID().toString(),
                    "topic", request.getParams().get("topic"),
                    "status", "CREATED"
            );
        }
        return Map.of(
                "error", "Unknown tool"
        );
    }

    @PostMapping
    public JsonRpcResponse handle(@RequestBody JsonRpcRequest req) {

        try {
            return switch (req.getMethod()) {
                case "tools.list" -> new JsonRpcResponse("2.0", req.getId(), listTools(), null);
                case "tools.call" ->
                        new JsonRpcResponse("2.0", req.getId(), callTool((Map<String, Object>) req.getParams()), null);
                case "resources.list" -> new JsonRpcResponse("2.0", req.getId(), listResources(), null);
                case "resources.read" ->
                        new JsonRpcResponse("2.0", req.getId(), readResource((Map<String, Object>) req.getParams()), null);
                default -> new JsonRpcResponse(
                        "2.0",
                        req.getId(),
                        null,
                        new JsonRpcError(-32601, "Method not found", null)
                );
            };
        } catch (Exception e) {
            return new JsonRpcResponse(
                    "2.0",
                    req.getId(),
                    null,
                    new JsonRpcError(-32000, e.getMessage(), null)
            );
        }
    }

    private List<McpTool> listTools() {
        return List.of(
                new McpTool("create_video", "创建短视频", Map.of(
                        "type","object",
                        "properties", Map.of(
                                "topic", Map.of("type","string"),
                                "duration", Map.of("type","number")
                        ),
                        "required", List.of("topic")
                ))
        );
    }

    private Map<String,Object> callTool(Map<String,Object> params) {
        String name = (String) params.get("name");
        Map<String,Object> args = (Map<String,Object>) params.get("arguments");
        if("create_video".equals(name)){
            return Map.of(
                    "videoId", UUID.randomUUID().toString(),
                    "status","CREATED",
                    "topic", args.get("topic")
            );
        }
        throw new RuntimeException("Tool not found");
    }

    private List<McpResource> listResources() {
        return List.of(
                new McpResource("video://list", "用户视频列表", Map.of("type","array")),
                new McpResource("video://stats", "视频播放数据", Map.of("type","object")),
                new McpResource("trend://hot", "热门话题", Map.of("type","array"))
        );
    }

    private Object readResource(Map<String,Object> params){
        String name = (String) params.get("name");
        return switch (name) {
            case "video://list" -> List.of(
                    Map.of("videoId", "v1", "topic", "育儿"),
                    Map.of("videoId", "v2", "topic", "科普")
            );
            case "video://stats" -> Map.of(
                    "v1", Map.of("views", 100, "likes", 20),
                    "v2", Map.of("views", 50, "likes", 5)
            );
            case "trend://hot" -> List.of("育儿", "科普", "教育");
            default -> throw new RuntimeException("Resource not found");
        };
    }
}
