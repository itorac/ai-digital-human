package com.ai.digital.service.ainovel.v2;

import com.ai.digital.entity.ainovel.v2.AiNovelMeta;
import com.ai.digital.mapper.ainovel.v2.AiNovelMetaMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AiNovelGenerationService {

    @Autowired
    private AiNovelMetaMapper novelMapper;

    @Autowired
    private AiNovelGenerationAgent agent;

    @Transactional
    @Async("taskExecutor")
    public void generateAllChapters(Long novelId) {
        AiNovelMeta novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new IllegalStateException("Novel not found");
        }
        if ("completed".equals(novel.getStatus())) {
            return;
        }
        int current = Optional.ofNullable(novel.getCurrentChapters()).orElse(0);
        int target = novel.getTargetChapters();
        for (int i = current + 1; i <= target; i++) {
            agent.generateChapter(novelId, i);
            // 重新查一次，防止中途被标 completed
            AiNovelMeta refreshed = novelMapper.selectById(novelId);
            if ("completed".equals(refreshed.getStatus())) {
                break;
            }
        }
    }
}
