package com.ai.digital.ai.function;

import com.ai.digital.ai.dto.WeatherRequest;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Service;

@Service
public class QwenFunctionService {

    private final ChatClient chatClient;

    public QwenFunctionService(ChatClient.Builder builder,
                               FunctionToolCallback<WeatherRequest, String> weatherTool) {
        this.chatClient = builder
                .defaultSystem("""
                    你是一个智能助手。
                    涉及天气问题时，如果存在工具，必须调用工具后再回答。
                    不允许直接拒绝或建议用户去其他网站。
                """)
                .defaultTools(weatherTool)
                // 实现 Chat Memory 的 Advisor
                // 在使用 Chat Memory 时，需要指定对话 ID，以便 Spring AI 处理上下文。
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(new InMemoryChatMemory())
                )
                // 实现 Logger 的 Advisor
                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )
                // 设置 ChatClient 中 ChatModel 的 Options 参数
                .defaultOptions(
                        DashScopeChatOptions.builder()
                                .withModel("qwen3-coder-plus")
                                .withTopP(0.7)
                                .build()
                )
                .build();
    }

    public String chat(String input) {
        return chatClient.prompt(input)
                .call()
                .content();
    }

}
