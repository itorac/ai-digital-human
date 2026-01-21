package com.ai.digital.controller.ainovel;

import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.dto.ainovel.v2.CreateNovelRequest;
import com.ai.digital.entity.ainovel.v2.AiChapterQualityScore;
import com.ai.digital.entity.ainovel.v2.AiNovelMeta;
import com.ai.digital.mapper.ainovel.v2.AiChapterQualityScoreMapper;
import com.ai.digital.mapper.ainovel.v2.AiNovelMetaMapper;
import com.ai.digital.service.ainovel.v2.AiNovelGenerationAgent;
import com.ai.digital.service.ainovel.v2.AiNovelGenerationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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


    @PostMapping("/create")
    public ResultResponse<Long> create(@RequestBody CreateNovelRequest req) {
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
        return ResultResponse.success(novel.getId());
    }


    @PostMapping("/{novelId}/generate-all")
    public ResultResponse<String> generateAll(@PathVariable Long novelId) {
        aiNovelGenerationService.generateAllChapters(novelId);
        return ResultResponse.success("generation started");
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


    @PostMapping("/{versionId}/human-score")
    public void score(
            @PathVariable Long versionId,
            @RequestParam int score,
            @RequestParam(required = false) String comment) {
        AiChapterQualityScore qs = aiChapterQualityScoreMapper.selectOne(
                new LambdaQueryWrapper<AiChapterQualityScore>()
                        .eq(AiChapterQualityScore::getChapterVersionId, versionId)
        );
        qs.setHumanScore(score);
        qs.setFinalScore(score);
        qs.setComment(comment);
        aiChapterQualityScoreMapper.updateById(qs);
    }
}
