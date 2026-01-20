package com.ai.digital.service.ainovel.impl;
import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.entity.ainovel.Chapter;
import com.ai.digital.mapper.ainovel.ChapterMapper;
import com.ai.digital.service.ainovel.ChapterService;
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
     * 构建上下文：取前3章的标题+前100字作为剧情摘要
     */
    private String buildContext(Long novelId, int currentChapterNum) {
        if (currentChapterNum <= 1) return "";

        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getNovelId, novelId)
                .lt(Chapter::getChapterNumber, currentChapterNum)
                .orderByDesc(Chapter::getChapterNumber)
                .last("LIMIT 3");

        List<Chapter> prevChapters = chapterMapper.selectList(wrapper);
        StringBuilder sb = new StringBuilder();

        // 按时间顺序拼接（最早到最近）
        for (int i = prevChapters.size() - 1; i >= 0; i--) {
            Chapter c = prevChapters.get(i);
            String excerpt = (c.getContent() != null && c.getContent().length() > 100)
                    ? c.getContent().substring(0, 500)
                    : (c.getContent() == null ? "" : c.getContent());
            sb.append("第").append(c.getChapterNumber()).append("章《").append(c.getTitle()).append("》：")
                    .append(excerpt).append("...\n");
        }
        return "【故事背景】\n" + sb.toString() + "\n";
    }

    @Async("taskExecutor")
    public void generateChapter(Long novelId, int chapterNum) {
        try {
            // 保存占位章节
            Chapter chapter = new Chapter();
            chapter.setNovelId(novelId);
            chapter.setChapterNumber(chapterNum);
            chapter.setTitle("第 " + chapterNum + " 章");
            chapter.setStatus("generating");
            chapterMapper.insert(chapter);

            // 构建提示词
            String context = buildContext(novelId, chapterNum);
            String prompt = context + "请续写第 " + chapterNum + " 章，约2000字，风格连贯，不要重复。";
            // 调用大模型
            llmService.generate(prompt)
                    .subscribe(content -> {
                        chapter.setContent(content);
                        chapter.setWordCount(content.length());
                        chapter.setStatus("completed");
                        chapter.setUpdatedAt(LocalDateTime.now());
                        chapterMapper.updateById(chapter);
                        log.info("✅ 第 {} 章生成完成", chapterNum);
                    });

        } catch (Exception e) {
            log.error("生成第 {} 章失败", chapterNum, e);
            // 可扩展：记录失败状态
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
