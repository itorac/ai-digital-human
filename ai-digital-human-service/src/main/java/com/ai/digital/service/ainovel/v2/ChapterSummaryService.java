package com.ai.digital.service.ainovel.v2;


import com.ai.digital.entity.ainovel.v2.ChapterSummary;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ChapterSummaryService extends IService<ChapterSummary> {

    /**
     * 根据 chapterId 获取摘要
     */
    ChapterSummary getByChapterId(Long chapterId);

    /**
     * 保存或更新摘要（一章一条）
     */
    void saveOrUpdateByChapterId(ChapterSummary summary);
}
