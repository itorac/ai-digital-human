package com.ai.digital.service.ainovel.v2.impl;

import com.ai.digital.entity.ainovel.v2.ChapterSummary;
import com.ai.digital.mapper.ainovel.v2.ChapterSummaryMapper;
import com.ai.digital.service.ainovel.v2.ChapterSummaryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class ChapterSummaryServiceImpl extends ServiceImpl<ChapterSummaryMapper, ChapterSummary> implements ChapterSummaryService {

    @Override
    public ChapterSummary getByChapterId(Long chapterId) {
        return lambdaQuery()
                .eq(ChapterSummary::getChapterId, chapterId)
                .one();
    }

    @Override
    public void saveOrUpdateByChapterId(ChapterSummary summary) {
        ChapterSummary existing = getByChapterId(summary.getChapterId());
        if (existing != null) {
            summary.setId(existing.getId());
        }
        saveOrUpdate(summary);
    }
}
