package com.ai.digital.service.ainovel.v1.impl;
import com.ai.digital.entity.ainovel.v1.Novel;
import com.ai.digital.mapper.ainovel.v1.NovelMapper;
import com.ai.digital.service.ainovel.v1.ChapterService;
import com.ai.digital.service.ainovel.v1.NovelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class NovelServiceImpl extends ServiceImpl<NovelMapper, Novel> implements NovelService {


    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterService chapterService;

    @Async("taskExecutor")
    public void startGenerate(Long novelId, int totalChapters) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) return;
        novel.setStatus("generating");
        novel.setUpdatedAt(LocalDateTime.now());
        novelMapper.updateById(novel);
        for (int i = 1; i <= totalChapters; i++) {
            chapterService.generateChapter(novelId, i);
            try {
                Thread.sleep(800); // 避免请求过快（可根据 LLM 能力调整）
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        novel.setStatus("completed");
        novel.setUpdatedAt(LocalDateTime.now());
        novelMapper.updateById(novel);
    }

}
