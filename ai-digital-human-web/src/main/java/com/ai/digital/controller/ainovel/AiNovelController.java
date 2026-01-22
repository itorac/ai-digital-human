package com.ai.digital.controller.ainovel;

import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.dto.ainovel.v2.ChapterContentResponse;
import com.ai.digital.dto.ainovel.v2.CreateNovelRequest;
import com.ai.digital.entity.ainovel.v2.AiChapterQualityScore;
import com.ai.digital.entity.ainovel.v2.AiNovelMeta;
import com.ai.digital.mapper.ainovel.v2.AiChapterQualityScoreMapper;
import com.ai.digital.mapper.ainovel.v2.AiNovelMetaMapper;
import com.ai.digital.service.ainovel.v2.AiNovelChapterService;
import com.ai.digital.service.ainovel.v2.AiNovelGenerationAgent;
import com.ai.digital.service.ainovel.v2.AiNovelGenerationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v2/novel")
public class AiNovelController {

    @Autowired
    private AiNovelGenerationAgent agent;


    @Autowired
    private AiChapterQualityScoreMapper aiChapterQualityScoreMapper;

    @Autowired
    private AiNovelMetaMapper aiNovelMetaMapper;

    @Autowired
    private AiNovelGenerationService aiNovelGenerationService;

    @Autowired
    private AiNovelChapterService aiNovelChapterService;


    @PostMapping("/create")
    public ResultResponse<Map<String, Long>> create(@RequestBody CreateNovelRequest req) {
        AiNovelMeta novel = new AiNovelMeta();
        novel.setTitle(req.getTitle());
        novel.setGenre(req.getGenre());
        novel.setAuthor(req.getAuthor());
        novel.setOutline(req.getOutline());
        novel.setStatus("generating");
        novel.setCurrentWordCount(0);
        novel.setCurrentChapters(0);
        novel.setTargetChapters(req.getTargetChapters());
        aiNovelMetaMapper.insert(novel);
        return ResultResponse.success(Map.of("novelId", novel.getId()));
    }

    @PostMapping("/{novelId}/start")
    public ResultResponse<String> start(@PathVariable Long novelId) {
        agent.generateChapter(novelId, 1);
        return ResultResponse.success("started");
    }


    @PostMapping("/{novelId}/chapter/{chapterNumber}")
    public ResultResponse<String> generate(
            @PathVariable Long novelId,
            @PathVariable int chapterNumber) {
        agent.generateChapter(novelId, chapterNumber);
        return ResultResponse.success("ok");
    }


    @PostMapping("/{novelId}/generateAll")
    public ResultResponse<String> generateAll(@PathVariable Long novelId) {
        aiNovelGenerationService.generateAllChapters(novelId);
        return ResultResponse.success("generation started");
    }


    /**
     * 分页获取小说章节及内容
     * <p>
     * GET /api/novel/{novelId}/chapters?page=1&size=10&minChapter=1&maxChapter=10&keyword=第一
     */
    @GetMapping("/{novelId}/chapters")
    public ResultResponse<IPage<ChapterContentResponse>> getChapters(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer minChapter,
            @RequestParam(required = false) Integer maxChapter,
            @RequestParam(required = false) String keyword
    ) {
        return ResultResponse.success(aiNovelChapterService.pageChapterContent(novelId, page, size, minChapter, maxChapter, keyword));
    }
}
