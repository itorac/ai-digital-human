package com.ai.digital.service.ainovel.v2;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.entity.ainovel.v2.AiNovelMemoryVector;
import com.ai.digital.mapper.ainovel.v2.AiNovelMemoryVectorMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AiChapterSummaryService {

    @Autowired
    private DigitalHumanService llmService;

    @Autowired
    private AiNovelMemoryVectorMapper memoryMapper;


    public static final String CHAPTER_SUMMARY_PROMPT = """
            你是一个小说编辑，请将下面章节内容压缩成「长期记忆摘要」：
            
            要求：
            - 不超过 200 字
            - 只保留关键剧情推进
            - 明确人物关系变化
            - 删除情绪描写和修辞
            
            章节内容：
            {{chapterContent}}
            """;

    public void generateSummaryAndStore(
            Long novelId,
            String chapterContent
    ) {
        // ① 拼 Prompt
        String prompt = CHAPTER_SUMMARY_PROMPT
                .replace("{{chapterContent}}", chapterContent);
        // ② 调 LLM 生成摘要
        String summary = llmService.generateResponse(prompt);
        // ③ 对「摘要」做 embedding（重点）
        String vector = llmService.embedding(summary);
        // ④ 存入长期记忆表
        AiNovelMemoryVector memory = new AiNovelMemoryVector();
        memory.setNovelId(novelId);
        memory.setMemoryType("CHAPTER_SUMMARY");
        memory.setContent(summary);
        memory.setEmbedding(toJson(vector));
        memoryMapper.insert(memory);
    }

    private String toJson(String vector) {
        try {
            return new ObjectMapper().writeValueAsString(vector);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
