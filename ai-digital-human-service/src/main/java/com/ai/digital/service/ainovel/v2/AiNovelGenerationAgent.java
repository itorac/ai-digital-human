package com.ai.digital.service.ainovel.v2;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.dto.ainovel.v2.AiPrompt;
import com.ai.digital.entity.ainovel.v2.*;
import com.ai.digital.mapper.ainovel.v2.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AiNovelGenerationAgent {

    @Autowired
    private AiNovelMetaMapper aiNovelMetaMapper;

    @Autowired
    private AiNovelChapterMapper aiNovelChapterMapper;

    @Autowired
    private AiChapterContentVersionMapper aiChapterContentVersionMapper;

    @Autowired
    private AiNovelMemoryMapper aiNovelMemoryMapper;

    @Autowired
    private AiPromptTemplateMapper aiPromptTemplateMapper;

    @Autowired
    private AiPromptResolver aiPromptResolver;

    @Autowired
    private DigitalHumanService llmService;

    @Autowired
    private AiNovelMemoryService aiNovelMemoryService;

    @Autowired
    private AiPromptEvaluationService aiPromptEvaluationService;

    @Autowired
    private AiChapterQualityService aiChapterQualityService;

    @Autowired
    private AiChapterSummaryService aiChapterSummaryService;

    @Autowired
    private AiEmbeddingService embeddingService;

    @Autowired
    private AiNovelMemoryVectorService aiNovelMemoryVectorService;

    @Value("${prompt.ab:false}")
    private boolean prompt_ab;

    // ======= 章节生成核心入口 =======
    @Transactional
    public void generateChapter(Long novelId, int chapterNumber) {
        AiNovelMeta novel = aiNovelMetaMapper.selectById(novelId);
        if (novel == null) {
            throw new IllegalStateException("Novel not found");
        }

        // ===== 1️⃣ 终止闸门（达到目标章节或已完成） =====
        int current = Optional.ofNullable(novel.getCurrentChapters()).orElse(0);
        Integer target = novel.getTargetChapters();
        if ((target != null && current >= target) || "completed".equals(novel.getStatus())) {
            novel.setStatus("completed");
            aiNovelMetaMapper.updateById(novel);
            return;
        }

        // ===== 2️⃣ 章节准备 =====
        AiNovelChapter chapter = createChapter(novelId, chapterNumber);
        chapter.setStatus("generating");
        aiNovelChapterMapper.updateById(chapter);

        // ===== 3️⃣ 构建 Prompt（模板 + memory注入） =====
        AiPrompt prompt = aiPromptResolver.resolve("chapter");
        String finalPrompt = buildPrompt(novel, chapter, prompt.getTemplate());
        log.info("finalPrompt: {}", finalPrompt);

        // ===== 4️⃣ LLM 生成内容 + AB 测试 + fallback =====
        String finalContent = generateWithABAndFallback(finalPrompt, prompt);

        // ===== 5️⃣ 保存章节版本 =====
        AiChapterContentVersion aiVersion = createAiChapterContentVersion(chapter.getId(), finalContent, prompt.getPromptId());

        // ===== 6️⃣ AI 质量评分 =====
        aiChapterQualityService.aiScore(aiVersion.getId(), aiVersion.getContent());

        // ===== 7️⃣ 摘要 & Memory =====
        aiChapterSummaryService.generateSummaryAndStore(novelId, aiVersion.getContent());

        // ===== 8️⃣ 章节标题生成 =====
        String chapterTitle = generateChapterTitle(aiVersion.getContent());
        chapter.setTitle(chapterTitle);
        chapter.setLatestVersionId(aiVersion.getId());
        chapter.setStatus("completed");
        aiNovelChapterMapper.updateById(chapter);

        // ===== 9️⃣ 小说统计更新 =====
        novel.setCurrentWordCount(Optional.ofNullable(novel.getCurrentWordCount()).orElse(0) + aiVersion.getWordCount());
        novel.setCurrentChapters(current + 1);
        aiNovelMetaMapper.updateById(novel);

        // ===== 🔟 每5章压缩 Memory =====
        aiNovelMemoryService.compressMemory(novelId, current + 1);

        // ===== 1️⃣1️⃣ embedding 存储 =====
        String summary = extractSummary(finalContent);
        embeddingService.store(novelId, "summary", summary);
    }

    /**
     * 创建或加载章节
     */
    private AiNovelChapter createChapter(Long novelId, int chapterNumber) {
        AiNovelChapter chapter = aiNovelChapterMapper.selectOne(
                new LambdaQueryWrapper<AiNovelChapter>()
                        .eq(AiNovelChapter::getNovelId, novelId)
                        .eq(AiNovelChapter::getChapterNumber, chapterNumber)
        );
        if (chapter != null) return chapter;
        AiNovelChapter c = new AiNovelChapter();
        c.setNovelId(novelId);
        c.setChapterNumber(chapterNumber);
        c.setStatus("pending");
        aiNovelChapterMapper.insert(c);
        return c;
    }

    /**
     * 构建最终 Prompt（包含 Memory 注入）
     */
    private String buildPrompt(AiNovelMeta novel, AiNovelChapter chapter, String template) {
        // 调用长期记忆向量检索
        List<AiNovelMemoryVector> relevantMemories = aiNovelMemoryVectorService.searchRelevantMemory(
                novel.getId(),
                novel.getOutline() != null ? novel.getOutline() : ""
        );
        String memoryText = relevantMemories.stream()
                .map(AiNovelMemoryVector::getContent)
                .collect(Collectors.joining("\n"));
        return template
                .replace("{{novel_title}}", novel.getTitle())
                .replace("{{outline}}", Objects.toString(novel.getOutline(), ""))
                .replace("{{chapter_number}}", chapter.getChapterNumber().toString())
                .replace("{{memory}}", memoryText);
    }

    /**
     * LLM 生成 + AB 测试 + fallback
     */
    private String generateWithABAndFallback(String finalPrompt, AiPrompt prompt) {
        if (!prompt_ab) {
            return llmService.generateResponse(finalPrompt + "\n【风格加强】");
        }

        // AB 测试两条 Prompt
        String contentA = llmService.generateResponse(finalPrompt);
        String contentB = llmService.generateResponse(finalPrompt + "\n【风格加强】");

        // 自动评估
        int winner = aiPromptEvaluationService.evaluate(contentA, contentB);
        return winner == 1 ? contentA : contentB;
    }

    /**
     * 保存章节版本
     */
    private AiChapterContentVersion createAiChapterContentVersion(Long chapterId, String content, Long promptId) {
        Integer maxVersion = aiChapterContentVersionMapper.selectObjs(
                        new LambdaQueryWrapper<AiChapterContentVersion>()
                                .eq(AiChapterContentVersion::getChapterId, chapterId)
                                .select(AiChapterContentVersion::getVersion)
                ).stream().map(v -> (Integer) v)
                .max(Integer::compareTo).orElse(0);

        AiChapterContentVersion version = new AiChapterContentVersion();
        version.setChapterId(chapterId);
        version.setContent(content);
        version.setWordCount(content.length());
        version.setVersion(maxVersion + 1);
        version.setPromptTemplateId(promptId);
        version.setModelName(llmService.getProvider());
        version.setStatus("success");
        int rows = aiChapterContentVersionMapper.insert(version);
        log.info("Inserted chapter version: rows={}, id={}", rows, version.getId());
        return version;
    }

    /**
     * 生成章节标题
     */
    private String generateChapterTitle(String content) {
        String titlePrompt = """
                你是一个小说编辑，请为以下章节内容生成一个章节标题。
                要求：
                - 10～20 字
                - 不要标点符号
                - 不要出现“第X章”
                - 体现本章核心事件
                
                章节内容：
                """ + content;
        String chapterTitle = llmService.generateResponse(titlePrompt)
                .replaceAll("[\\r\\n]", "")
                .trim();
        if (chapterTitle.length() > 30) {
            chapterTitle = chapterTitle.substring(0, 30);
        }
        return chapterTitle;
    }

    /**
     * 简单摘要抽取
     */
    private String extractSummary(String chapterText) {
        return chapterText.length() > 300 ? chapterText.substring(0, 300) : chapterText;
    }
}