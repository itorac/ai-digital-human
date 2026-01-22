package com.ai.digital.service.ainovel.v2;


import com.ai.digital.dto.ainovel.v2.ChapterContentResponse;
import com.ai.digital.entity.ainovel.v2.AiChapterContentVersion;
import com.ai.digital.entity.ainovel.v2.AiNovelChapter;
import com.ai.digital.mapper.ainovel.v2.AiChapterContentVersionMapper;
import com.ai.digital.mapper.ainovel.v2.AiNovelChapterMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiNovelChapterService {


    @Autowired
    private AiNovelChapterMapper chapterMapper;

    @Autowired
    private AiChapterContentVersionMapper versionMapper;

    /**
     * 分页查询小说章节内容
     *
     * @param novelId    小说 ID
     * @param page       当前页（1 开始）
     * @param size       每页条数
     * @param minChapter 可选：最小章节号
     * @param maxChapter 可选：最大章节号
     * @param keyword    可选：章节标题关键字
     * @return IPage 包含章节及最新版本内容
     */
    public IPage<ChapterContentResponse> pageChapterContent(
            Long novelId,
            int page,
            int size,
            Integer minChapter,
            Integer maxChapter,
            String keyword
    ) {
        // 分页对象
        Page<AiNovelChapter> pageRequest = new Page<>(page, size);

        // 构建查询条件
        LambdaQueryWrapper<AiNovelChapter> query = new LambdaQueryWrapper<AiNovelChapter>()
                .eq(AiNovelChapter::getNovelId, novelId)
                .ge(minChapter != null, AiNovelChapter::getChapterNumber, minChapter)
                .le(maxChapter != null, AiNovelChapter::getChapterNumber, maxChapter)
                .like(keyword != null && !keyword.isEmpty(), AiNovelChapter::getTitle, keyword)
                .orderByAsc(AiNovelChapter::getChapterNumber);

        // 查询分页章节
        IPage<AiNovelChapter> chapterPage = chapterMapper.selectPage(pageRequest, query);

        // 查询每章的最新版本内容
        List<ChapterContentResponse> dtoList = chapterPage.getRecords().stream().map(chapter -> {
            AiChapterContentVersion latestVersion = versionMapper.selectOne(
                    new LambdaQueryWrapper<AiChapterContentVersion>()
                            .eq(AiChapterContentVersion::getChapterId, chapter.getId())
                            .orderByDesc(AiChapterContentVersion::getVersion)
                            .last("LIMIT 1")
            );
            ChapterContentResponse dto = new ChapterContentResponse();
            dto.setChapterId(chapter.getId());
            dto.setChapterNumber(chapter.getChapterNumber());
            dto.setTitle(chapter.getTitle());
            if (latestVersion != null) {
                dto.setContent(latestVersion.getContent());
                dto.setWordCount(latestVersion.getWordCount());
            }
            return dto;
        }).toList();
        // 构造返回 IPage<ChapterContentResponse>
        Page<ChapterContentResponse> result = new Page<>();
        result.setCurrent(chapterPage.getCurrent());
        result.setSize(chapterPage.getSize());
        result.setTotal(chapterPage.getTotal());
        result.setRecords(dtoList);
        return result;
    }
}
