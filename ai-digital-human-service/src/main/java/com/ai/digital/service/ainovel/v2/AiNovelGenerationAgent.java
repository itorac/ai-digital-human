package com.ai.digital.service.ainovel.v2;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.dto.ainovel.v2.AiPrompt;
import com.ai.digital.entity.ainovel.v2.*;
import com.ai.digital.mapper.ainovel.v2.*;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
    AiChapterQualityService aiChapterQualityService;

    @Autowired
    private AiChapterSummaryService aiChapterSummaryService;

    @Transactional
    public void generateChapter(Long novelId, int chapterNumber) {
        AiNovelMeta novel = aiNovelMetaMapper.selectById(novelId);
        if (novel == null) {
            throw new IllegalStateException("Novel not found");
        }
        // =====  目标章节终止闸门（最关键）=====
        int current = Optional.ofNullable(novel.getCurrentChapters()).orElse(0);
        Integer target = novel.getTargetChapters();

        if (target != null && current >= target) {
            novel.setStatus("completed");
            aiNovelMetaMapper.updateById(novel);
            return;
        }

        // ===== 已完成小说直接跳过（防重复调用）=====
        if ("completed".equals(novel.getStatus())) {
            return;
        }

        // ===== 章节准备 =====
        AiNovelChapter chapter = getOrCreateChapter(novelId, chapterNumber);
        chapter.setStatus("generating");
        aiNovelChapterMapper.updateById(chapter);

        // ===== Prompt（模板优先 + 默认兜底）=====
        AiPrompt prompt = aiPromptResolver.resolve("chapter");
        String finalPrompt = buildPrompt(novel, chapter, prompt.getTemplate());

        // ===== A/B Prompt 自动评估 =====

        /**
         * 测试阶段暂时不用
         String contentA = llmService.generateResponse(finalPrompt);
         String contentB = llmService.generateResponse(finalPrompt + "\n【风格加强】");

         int winner = aiPromptEvaluationService.evaluate(contentA, contentB);
         String finalContent = winner == 1 ? contentA : contentB;
         **/
        String finalContent = llmService.generateResponse(finalPrompt + "\n【风格加强】");

        log.info("finalContent--->{}", finalContent);

        // ===== 保存版本 =====
        AiChapterContentVersion aiVersion = saveAiChapterContentVersion(chapter.getId(), finalContent, prompt.getPromptId());

        // ===== AI 质量评分 =====
        aiChapterQualityService.aiScore(aiVersion.getId(), aiVersion.getContent());

        // ===== 章节摘要 & Memory =====
        aiChapterSummaryService.generateSummaryAndStore(novelId, aiVersion.getContent());

        // ===== 生成章节标题 =====
        String titlePrompt = """
                你是一个小说编辑，请为以下章节内容生成一个章节标题。
                要求：
                - 10～20 字
                - 不要标点符号
                - 不要出现“第X章”
                - 体现本章核心事件
                
                章节内容：
                """ + aiVersion.getContent();

        String chapterTitle = llmService.generateResponse(titlePrompt)
                .replaceAll("[\\r\\n]", "")
                .trim();
        log.info("chapterTitle--->{}", chapterTitle);
        if (chapterTitle.length() > 30) {
            chapterTitle = chapterTitle.substring(0, 30);
        }
        chapter.setTitle(chapterTitle);
        chapter.setLatestVersionId(aiVersion.getId());
        chapter.setStatus("completed");
        aiNovelChapterMapper.updateById(chapter);

        // ===== 小说统计更新 =====
        novel.setCurrentWordCount(Optional.ofNullable(novel.getCurrentWordCount()).orElse(0) + aiVersion.getWordCount()
        );
        novel.setCurrentChapters(current + 1);
        aiNovelMetaMapper.updateById(novel);
        // ===== 每 5 章压缩 Memory =====
        if ((current + 1) % 5 == 0) {
            aiNovelMemoryService.compressMemory(novelId, chapterNumber);
        }
    }

    private String buildPrompt(
            AiNovelMeta novel,
            AiNovelChapter chapter,
            String template) {
        List<AiNovelMemory> memories = aiNovelMemoryMapper.selectList(
                new LambdaQueryWrapper<AiNovelMemory>()
                        .eq(AiNovelMemory::getNovelId, novel.getId())
        );
        String memoryText = memories.stream()
                .map(AiNovelMemory::getContent)
                .collect(Collectors.joining("\n"));
        return template
                .replace("{{novel_title}}", novel.getTitle())
                .replace("{{outline}}",
                        Objects.toString(novel.getOutline(), ""))
                .replace("{{chapter_number}}",
                        chapter.getChapterNumber().toString())
                .replace("{{memory}}", memoryText);
    }

    public AiNovelChapter getOrCreateChapter(Long novelId, int chapterNumber) {
        AiNovelChapter chapter = aiNovelChapterMapper.selectOne(
                new LambdaQueryWrapper<AiNovelChapter>()
                        .eq(AiNovelChapter::getNovelId, novelId)
                        .eq(AiNovelChapter::getChapterNumber, chapterNumber)
        );
        if (chapter != null) {
            return chapter;
        }
        AiNovelChapter c = new AiNovelChapter();
        c.setNovelId(novelId);
        c.setChapterNumber(chapterNumber);
        c.setStatus("pending");
        aiNovelChapterMapper.insert(c);
        return c;
    }

    public AiChapterContentVersion saveAiChapterContentVersion(
            Long chapterId, String content, Long promptId) {
        Integer maxVersion = aiChapterContentVersionMapper.selectObjs(
                        new LambdaQueryWrapper<AiChapterContentVersion>()
                                .eq(AiChapterContentVersion::getChapterId, chapterId)
                                .select(AiChapterContentVersion::getVersion)
                ).stream().map(v -> (Integer) v)
                .max(Integer::compareTo).orElse(0);
        log.info("maxVersion---->:{}", maxVersion);
        AiChapterContentVersion aiChapterContentVersion = new AiChapterContentVersion();
        aiChapterContentVersion.setChapterId(chapterId);
        aiChapterContentVersion.setContent(content);
        aiChapterContentVersion.setWordCount(content.length());
        aiChapterContentVersion.setVersion(maxVersion + 1);
        aiChapterContentVersion.setPromptTemplateId(promptId);
        aiChapterContentVersion.setModelName(llmService.getProvider());
        aiChapterContentVersion.setStatus("success");
        int rows = aiChapterContentVersionMapper.insert(aiChapterContentVersion);
        log.info("-------rows={}, id={}", rows, aiChapterContentVersion.getId());
        return aiChapterContentVersion;
    }
}