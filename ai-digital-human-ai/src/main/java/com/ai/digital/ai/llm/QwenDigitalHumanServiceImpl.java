package com.ai.digital.ai.llm;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.dto.PromptMessage;
import com.ai.digital.common.exception.AiException;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "qwen")
public class QwenDigitalHumanServiceImpl implements DigitalHumanService {

    private final ChatClient chatClient;

    public QwenDigitalHumanServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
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


    @Override
    public String generateResponse(String prompt) {
        return generateContent(prompt);
    }

    @Override
    public String generateResponse(List<PromptMessage> messages) {
        // 1️⃣ 创建消息字符串，将消息拼接成一个完整的文本
        StringBuilder promptText = new StringBuilder();
        for (PromptMessage message : messages) {
            // 根据角色拼接文本，假设每个消息包含 role 和 content 字段
            promptText.append(message.getRole()).append(": ").append(message.getContent()).append("\n");
        }
        // 2️⃣ 调用 Qwen API 获取响应
        try {
            return generateQwenResponse(promptText.toString());
        } catch (Exception e) {
            log.error("Qwen API call failed", e);
            throw new RuntimeException("Failed to call Qwen API: " + e.getMessage(), e);
        }
    }

    // 方法：调用 Qwen API 生成响应
    private String generateQwenResponse(String promptText) {
        // 5️⃣ 使用 chatClient 生成响应
        return this.chatClient.prompt()
                .user(promptText)  // 将构建的文本传递给 Qwen API
                .call()
                .content();  // 获取 Qwen 的返回内容
    }

    @Override
    public Mono<String> generate(String prompt) {
        return Mono.fromCallable(() -> generateContent(prompt))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(e -> new AiException("Qwen generation failed", e));
    }

    @Override
    public String embedding(String text) {
        List<Float> vector = new ArrayList<>();
        for (int i = 0; i < 128; i++) {
            vector.add((float) Math.random());
        }
        return toJson(vector);
    }

    private String toJson(List<Float> vector) {
        try {
            return new ObjectMapper().writeValueAsString(vector);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String generateContent(String prompt) {
        return this.chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }


    @Override
    public String getProvider() {
        return "qwen3-coder-plus";
    }
}