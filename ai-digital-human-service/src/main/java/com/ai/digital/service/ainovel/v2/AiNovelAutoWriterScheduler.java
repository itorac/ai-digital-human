package com.ai.digital.service.ainovel.v2;

import com.ai.digital.entity.ainovel.v2.AiNovelChapter;
import com.ai.digital.entity.ainovel.v2.AiNovelMeta;
import com.ai.digital.mapper.ainovel.v2.AiNovelChapterMapper;
import com.ai.digital.mapper.ainovel.v2.AiNovelMetaMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class AiNovelAutoWriterScheduler {

    @Autowired
    private AiNovelMetaMapper novelMapper;

    @Autowired
    private AiNovelChapterMapper chapterMapper;

    @Autowired
    private AiNovelGenerationAgent agent;


    @Scheduled(fixedDelay = 5000)
    public void run() {
        List<AiNovelMeta> novels = novelMapper.selectList(
                new LambdaQueryWrapper<AiNovelMeta>()
                        .eq(AiNovelMeta::getStatus, "generating")
        );

        for (AiNovelMeta novel : novels) {

            Integer maxChapter = chapterMapper.selectObjs(
                            new LambdaQueryWrapper<AiNovelChapter>()
                                    .eq(AiNovelChapter::getNovelId, novel.getId())
                                    .select(AiNovelChapter::getChapterNumber)
                    ).stream().map(v -> (Integer) v)
                    .max(Integer::compareTo).orElse(0);

            agent.generateChapter(novel.getId(), maxChapter + 1);
        }
    }
}
