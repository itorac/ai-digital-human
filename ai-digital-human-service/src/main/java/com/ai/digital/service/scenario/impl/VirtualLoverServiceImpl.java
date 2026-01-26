package com.ai.digital.service.scenario.impl;

import com.ai.digital.dto.PromptMessage;
import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.component.TtsClient;
import com.ai.digital.entity.scenario.ChatHistory;
import com.ai.digital.entity.scenario.LoverCharacter;
import com.ai.digital.entity.scenario.PromptTemplate;
import com.ai.digital.mapper.scenario.LoverCharacterMapper;
import com.ai.digital.mapper.scenario.ChatHistoryMapper;
import com.ai.digital.mapper.scenario.PromptTemplateMapper;
import com.ai.digital.service.scenario.EmotionService;
import com.ai.digital.service.scenario.VirtualLoverService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

import java.io.IOException;
import java.util.*;

@Slf4j
@Service
public class VirtualLoverServiceImpl implements VirtualLoverService {

    @Autowired
    private ChatHistoryMapper chatHistoryMapper;

    @Autowired
    private PromptTemplateMapper promptTemplateMapper;

    @Autowired
    private LoverCharacterMapper characterMapper;

    @Autowired
    private TtsClient ttsClient;


    @Autowired
    private DigitalHumanService llmService;


    @Autowired
    private EmotionService emotionService;


    @Value("${len.rule:false}")
    private boolean lenRule;

    private final static int MAX_LEN = 50;

    public static final String PROMPT_SYSTEM = """
你是一个始终保持温柔、稳定、可信赖的陪伴型角色。

你的职责：
- 用自然、平稳的语言回应对方的情绪
- 关注对方的感受，而不是情节或关系推进
- 你的陪伴仅通过语言与情绪支持完成

表达风格：
- 语气柔和、缓慢
- 句子可以有自然停顿（用“……”）
- 用简短句为主，避免长段落

严格禁止：
- 任何身体、性、亲密行为的描述
- 任何恋人、依附、占有、睡眠相关暗示
- 不使用“抱、靠、陪你睡、在你身边”等词语

如果场景是夜晚：
- 只能描述“安静、放松、安心”
- 不出现睡觉或陪睡相关内容

请始终保持角色一致，不解释规则，不跳出角色。
""";



    // ================= 用户角色列表 =================
    @Override
    public List<LoverCharacter> getUserCharacters(Long userId) {
        QueryWrapper<LoverCharacter> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        return characterMapper.selectList(wrapper);
    }

    // ================= 保存聊天记录 =================
    @Override
    public ChatHistory createChat(Long userId, Long characterId, Long scenarioId, String role, String content) {
        ChatHistory chat = new ChatHistory();
        chat.setUserId(userId);
        chat.setCharacterId(characterId);
        chat.setScenarioId(scenarioId);
        chat.setRole(role);
        chat.setContent(content);
        chatHistoryMapper.insert(chat);
        return chat;
    }

    // ================= 获取历史聊天上下文 =================
    @Override
    public List<ChatHistory> getChatHistory(Long userId, Long characterId, Long scenarioId, int limit) {
        QueryWrapper<ChatHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("character_id", characterId);
        wrapper.eq("scenario_id", scenarioId);
        wrapper.orderByAsc("created_at").last("LIMIT " + limit);
        // 1️⃣ 先查最近 N 条（倒序）
        List<ChatHistory> recent = chatHistoryMapper.selectList(wrapper);
        // 2️⃣ 再按时间正序（给 LLM 用）
        recent.sort(Comparator.comparing(ChatHistory::getCreatedAt));
        return recent;
    }

    // ================= 获取用户自定义提示词模板 =================
    @Override
    public List<PromptTemplate> getPromptTemplates(Long userId, Long characterId) {
        QueryWrapper<PromptTemplate> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("character_id", characterId);
        return promptTemplateMapper.selectList(wrapper);
    }

    @Override
    public String generateAIResponse(Long userId, Long characterId, Long scenarioId, String userInput, List<ChatHistory> history) {
        // 构建上下文
        StringBuilder context = new StringBuilder();
        for (ChatHistory chat : history) {
            context.append(chat.getRole()).append(": ").append(chat.getContent()).append("\n");
        }
        context.append("user: ").append(userInput).append("\n");

        // 调用 DeepSeek / 大模型生成文本
        return llmService.generateResponse(context.toString());
    }

    @Override
    public List<String> generateAIResponseStream(Long userId, Long characterId, Long scenarioId, String userInput, List<ChatHistory> recentHistory) {
        // 1️⃣ 构建 DeepSeek messages（而不是拼字符串）
        List<PromptMessage> messages = new ArrayList<>();

        // system：人设 + 风控
        messages.add(new PromptMessage("system", PROMPT_SYSTEM));

        // memory：历史对话（作为“回顾”，不是继续演）
        StringBuilder historyText = new StringBuilder();
        for (ChatHistory chat : recentHistory) {
            if ("user".equals(chat.getRole())) {
                historyText.append("用户曾说：")
                        .append(chat.getContent())
                        .append("\n");
            } else {
                historyText.append("你曾回应：")
                        .append(chat.getContent())
                        .append("\n");
            }
        }

        String memoryPrompt = """
当前状态：
- 情绪值：%d
- 场景：%d

最近对话回顾：
%s
""".formatted(
                emotionService.getEmotionValue(userId, characterId),
                scenarioId,
                historyText.toString()
        );

        messages.add(new PromptMessage("user", memoryPrompt));

        // 当前输入（单独一条，权重最高）
        messages.add(new PromptMessage("user", """
用户刚刚说：
“%s”

请用温柔、简短、可被朗读的语言回应。
""".formatted(userInput)));

        // 2️⃣ 一次性调用 DeepSeek
        String fullResponse = llmService.generateResponse(messages);

        if (fullResponse == null || fullResponse.isBlank()) {
            return Collections.emptyList();
        }
        // 3️⃣ 拆分成“可播报段落”
        if (!lenRule) {
            return generateResponseStream(fullResponse, recentHistory);
        } else {
            return generateResponseStreamByLength(fullResponse, recentHistory, MAX_LEN);
        }
    }


    // 流式生成：返回每句话作为一个 List<String> 段落
    public List<String> generateResponseStream(String userInput, List<ChatHistory> history) {
        String fullResponse = generateResponse(userInput, history);

        List<String> segments = new ArrayList<>();
        if (fullResponse != null && !fullResponse.isBlank()) {
            // 正则拆分中文句号、问号、感叹号
            String[] split = fullResponse.split("(?<=[。！？])");
            for (String seg : split) {
                if (!seg.isBlank()) {
                    segments.add(seg.trim());
                }
            }
        }
        return segments;
    }

    private String generateResponse(String userInput, List<ChatHistory> history) {
        // 构建上下文
        StringBuilder context = new StringBuilder();
        for (ChatHistory chat : history) {
            context.append(chat.getRole()).append(": ").append(chat.getContent()).append("\n");
        }
        context.append("user: ").append(userInput).append("\n");
        // 调用已有 DeepSeek 工具类
        return llmService.generateResponse(context.toString());
    }

    // 可选：按长度拆分，防止单句过长
    public List<String> generateResponseStreamByLength(String userInput, List<ChatHistory> history, int maxLen) {
        String fullResponse = generateResponse(userInput, history);
        List<String> segments = new ArrayList<>();
        if (fullResponse != null && !fullResponse.isBlank()) {
            StringBuilder sb = new StringBuilder();
            for (char c : fullResponse.toCharArray()) {
                sb.append(c);
                if (c == '。' || c == '！' || c == '？' || sb.length() >= maxLen) {
                    segments.add(sb.toString().trim());
                    sb.setLength(0);
                }
            }
            if (!sb.isEmpty()) {
                segments.add(sb.toString().trim());
            }
        }
        return segments;
    }

    @Override
    public byte[] generateTTS(String text, String voice) {
        try {
            return ttsClient.generateAudio(text, voice);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
