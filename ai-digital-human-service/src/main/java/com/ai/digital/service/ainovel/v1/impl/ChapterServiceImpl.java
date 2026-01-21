package com.ai.digital.service.ainovel.v1.impl;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.entity.ainovel.v1.Chapter;
import com.ai.digital.mapper.ainovel.v1.ChapterMapper;
import com.ai.digital.service.ainovel.v1.ChapterService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
public class ChapterServiceImpl extends ServiceImpl<ChapterMapper, Chapter> implements ChapterService {


    @Autowired
    private ChapterMapper chapterMapper;


    @Autowired
    private DigitalHumanService llmService;

    /**
     * 构建上下文：取前5章的标题+前150字作为剧情摘要
     */
    private String buildContext(Long novelId, int currentChapterNum) {
        if (currentChapterNum <= 1) {
            return "";
        }
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getNovelId, novelId)
                .lt(Chapter::getChapterNumber, currentChapterNum)
                .orderByDesc(Chapter::getChapterNumber)
                .last("LIMIT 5");
        List<Chapter> prevChapters = chapterMapper.selectList(wrapper);
        StringBuilder sb = new StringBuilder();

        // 按章节顺序拼接（从最早到最近）
        for (int i = prevChapters.size() - 1; i >= 0; i--) {
            Chapter c = prevChapters.get(i);
            String excerpt = (c.getContent() != null && c.getContent().length() > 150)
                    ? c.getContent().substring(0, 150)
                    : (c.getContent() == null ? "" : c.getContent());
            sb.append("第").append(c.getChapterNumber()).append("章《").append(c.getTitle()).append("》：")
                    .append(excerpt).append("...\n");
        }
        return "【故事背景】\n" + sb.toString() + "\n";
    }

    /**
     * 异步生成单章（标题 + 正文均由 AI 生成）
     */
    @Async("taskExecutor")
    public void generateChapter(Long novelId, int chapterNum) {
        Chapter chapter = null;
        try {
            // 1. 插入占位章节
            chapter = new Chapter();
            chapter.setNovelId(novelId);
            chapter.setChapterNumber(chapterNum);
            chapter.setTitle("生成中...");
            chapter.setStatus("generating");
            chapter.setCreatedAt(LocalDateTime.now());
            chapterMapper.insert(chapter); // MyBatis-Plus 会回填 ID

            // 2. 构建上下文
            String context = buildContext(novelId, chapterNum);

            // 3. 【新增】AI 生成标题
            String titlePrompt = context +
                    "请为第 " + chapterNum + " 章生成一个简洁、有文学感的中文标题（不超过15字），" +
                    "不要包含“第X章”、引号、序号或标点开头，直接返回标题文字。";

            String rawTitle = llmService.generate(titlePrompt).block(); // 同步等待

            String finalTitle = "第 " + chapterNum + " 章"; // 默认兜底
            if (rawTitle != null) {
                finalTitle = rawTitle
                        .trim()
                        // 开头清理
                        .replaceAll("^[\"“”‘’'《》【】\\d\\s:：.。]+", "")
                        // 结尾清理
                        .replaceAll("[\"“”‘’'《》】\\s]+$", "")
                        // 多空格压缩
                        .replaceAll("\\s+", " ")
                        .trim();
                if (finalTitle.isEmpty() || finalTitle.length() > 20) {
                    finalTitle = "第 " + chapterNum + " 章";
                }
            }

            // 4. 生成正文（使用生成的标题作为引导）
            String contentPrompt = context +
                    "当前章节标题：《" + finalTitle + "》\n" +
                    "请根据以上背景和标题，续写本章内容，约2000字，风格连贯，不要重复已有情节，不要在正文中重复标题。";

            String content = llmService.generate(contentPrompt).block();

            // 5. 更新章节
            chapter.setTitle(finalTitle);
            chapter.setContent(content);
            chapter.setWordCount(content != null ? content.length() : 0);
            chapter.setStatus("completed");
            chapter.setUpdatedAt(LocalDateTime.now());
            chapterMapper.updateById(chapter);

            log.info("✅ 第 {} 章《{}》生成完成", chapterNum, finalTitle);

        } catch (Exception e) {
            log.error("❌ 生成第 {} 章失败", chapterNum, e);

            // 尝试标记为失败
            if (chapter != null && chapter.getId() != null) {
                try {
                    chapter.setStatus("failed");
                    chapter.setUpdatedAt(LocalDateTime.now());
                    chapterMapper.updateById(chapter);
                } catch (Exception updateEx) {
                    log.warn("更新章节 {} 状态为 failed 失败", chapter.getId(), updateEx);
                }
            }
        }
    }

    public IPage<Chapter> getChaptersByNovelId(Long novelId, int page, int size) {
        Page<Chapter> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getNovelId, novelId)
                .orderByAsc(Chapter::getChapterNumber);
        return chapterMapper.selectPage(pageObj, wrapper);
    }

    public long countChapters(Long novelId) {
        return chapterMapper.selectCount(
                new LambdaQueryWrapper<Chapter>().eq(Chapter::getNovelId, novelId)
        );
    }

}
