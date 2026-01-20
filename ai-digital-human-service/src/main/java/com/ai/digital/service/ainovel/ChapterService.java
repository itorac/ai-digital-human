package com.ai.digital.service.ainovel;
import com.ai.digital.entity.ainovel.Chapter;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;


public interface ChapterService extends IService<Chapter> {

    public void generateChapter(Long novelId, int chapterNum);

    public IPage<Chapter> getChaptersByNovelId(Long novelId, int page, int size);

    public long countChapters(Long novelId);
}