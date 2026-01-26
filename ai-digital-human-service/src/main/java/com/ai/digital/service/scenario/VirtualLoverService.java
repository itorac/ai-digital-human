package com.ai.digital.service.scenario;

import com.ai.digital.entity.scenario.ChatHistory;
import com.ai.digital.entity.scenario.LoverCharacter;
import com.ai.digital.entity.scenario.PromptTemplate;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.List;

public interface VirtualLoverService {

    // 获取用户角色列表
    List<LoverCharacter> getUserCharacters(Long userId);

    // 创建新的对话
    ChatHistory createChat(Long userId, Long characterId, Long scenarioId, String role, String content);

    // 获取用户对话历史
    List<ChatHistory> getChatHistory(Long userId, Long characterId, Long scenarioId,int limit);

    // 获取角色的提示词模板
    List<PromptTemplate> getPromptTemplates(Long userId, Long characterId);

    // 生成 AI 回复（DeepSeek + 连续性）
    String generateAIResponse(Long userId, Long characterId, Long scenarioId, String userInput, List<ChatHistory> history);


    //流式生成 AI 响应，返回每一段文本
    List<String> generateAIResponseStream(Long userId, Long characterId, Long scenarioId, String userInput, List<ChatHistory> recentHistory);


    // TTS 生成语音并连续播放
    byte[] generateTTS(String text, String voice);


}
