package com.ai.digital.controller.scenario;

import com.ai.digital.common.utils.EmotionTextProcessor;
import com.ai.digital.common.utils.SsmlBuilder;
import com.ai.digital.dto.scenario.ChatRequest;
import com.ai.digital.dto.scenario.ChatResponse;
import com.ai.digital.entity.scenario.ChatHistory;
import com.ai.digital.service.scenario.VirtualLoverService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Base64;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/lover")
public class VirtualLoverController {

    @Autowired
    private VirtualLoverService virtualLoverService;

    // ================= 接收用户输入 + AI回复 + TTS =================
    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        // 1️⃣ 保存用户消息
        ChatHistory userChat = virtualLoverService.createChat(
                request.getUserId(),
                request.getCharacterId(),
                request.getScenarioId(),
                "user",
                request.getMessage()
        );

        // 2️⃣ 获取历史上下文（可用于 DeepSeek 生成连续回复）
        List<ChatHistory> history = virtualLoverService.getChatHistory(
                request.getUserId(),
                request.getCharacterId(),
                request.getScenarioId(),
                20
        );
        // 把刚保存的用户消息加入历史
        history.add(userChat);
        // 3️⃣ 调用 DeepSeek 生成 AI 回复
        String aiText = virtualLoverService.generateAIResponse(
                request.getUserId(),
                request.getCharacterId(),
                request.getScenarioId(),
                request.getMessage(),
                history   // <- 传入最近的聊天历史
        );
        // 4️⃣ 保存 AI 消息
        virtualLoverService.createChat(
                request.getUserId(),
                request.getCharacterId(),
                request.getScenarioId(),
                "ai",
                aiText
        );
        // 5️⃣ 调用 TTS 生成语音 (byte[])
        byte[] audioBytes = virtualLoverService.generateTTS(aiText, request.getVoice());

        // 6️⃣ 转 base64 返回
        String audioBase64 = Base64.getEncoder().encodeToString(audioBytes);

        // 7️⃣ 返回结果
        ChatResponse response = new ChatResponse();
        response.setText(aiText);
        response.setAudioBase64(audioBase64);
        return response;
    }

    @GetMapping(value = "/chat-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(ChatRequest request) {
        SseEmitter emitter = new SseEmitter(0L);
        new Thread(() -> {
            try {
                Long userId = request.getUserId();
                Long characterId = request.getCharacterId();
                Long scenarioId = request.getScenarioId();
                String message = request.getMessage();
                String voice = request.getVoice();
                // 1️⃣ 保存用户消息
                virtualLoverService.createChat(userId, characterId, scenarioId, "user", message);

                // 2️⃣ 最近上下文
                List<ChatHistory> history =
                        virtualLoverService.getChatHistory(userId, characterId, scenarioId, 20);

                // 3️⃣ DeepSeek 流式生成（语义段）
                List<String> segments =
                        virtualLoverService.generateAIResponseStream(userId,
                                characterId,
                                scenarioId,
                                message,
                                history);
                for (String segment : segments) {
                    segment = segment
                            .replaceAll("\\*+", "")
                            .replaceAll("陪你睡|抱着你|在你怀里|做爱|性交|啪啪|体外射|sm|SM|屁股|胸部|奶|乳|屁", "我会陪你慢慢放松");


                    // 保存 AI
                    virtualLoverService.createChat(userId, characterId, scenarioId, "ai", segment);
                    // 发文字
                    emitter.send(SseEmitter.event()
                            .name("text")
                            .data(segment));

                    String processedText = EmotionTextProcessor.process(segment);

                    String ssml = SsmlBuilder.build(
                            processedText,
                            voice,
                            "calm",
                            "-8%",
                            "+4Hz"
                    );

                    // TTS
                    byte[] audioBytes = virtualLoverService.generateTTS(ssml, voice);
                    String audioBase64 = Base64.getEncoder().encodeToString(audioBytes);

                    // 发音频
                    emitter.send(SseEmitter.event()
                            .name("audio")
                            .data(audioBase64));
                    Thread.sleep(200);
                }
                emitter.send(SseEmitter.event().name("end").data("done"));
                emitter.complete();

            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }).start();
        return emitter;
    }
}
