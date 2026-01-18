package com.ai.digital.ai.function;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.function.FunctionToolCallback;

import java.util.List;

@Service
public class QwenAgentService {

    private final ChatClient chatClient;

    public QwenAgentService(
            ChatClient.Builder builder,
            List<FunctionToolCallback<?, ?>> tools
    ) {
        this.chatClient = builder
                .defaultSystem("""
                你是一个智能助手。
                当用户询问【时间】相关问题时：
                1. 必须先调用 current_time
                2. 然后调用 ntp_check 校验时间
                3. 如果时间异常，要明确告知用户
                当用户问题涉及【股票、时间、查询】时，必须调用工具。
                你可以在内部调用工具并进行多步推理，
                但【绝对不要】向用户展示任何工具调用过程、JSON、函数名或中间步骤。
                你最终只输出【自然语言总结后的最终答案】。
                """)
                .defaultTools(tools)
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

    public String chat(String message) {
        var response = chatClient.prompt()
                .user(message)
                .call();
        return response.content();
    }
}
