package com.ai.digital.controller.ainovel;

import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.entity.ainovel.v1.Novel;
import com.ai.digital.service.ainovel.v1.ChapterService;
import com.ai.digital.service.ainovel.v1.NovelService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/novels")
public class NovelV1Controller {


    @Autowired
    private NovelService novelService;

    @Autowired
    private ChapterService chapterService;

    @PostMapping
    public ResultResponse<Novel> create(@RequestBody Novel novel) {
        novel.setStatus("completed");
        novelService.save(novel);
        return ResultResponse.success(novel);
    }

    @PostMapping("/generate")
    public ResultResponse<String> generate(@RequestParam Long id,
                                           @RequestParam(defaultValue = "100") int chapters) {
        novelService.startGenerate(id, chapters);
        return ResultResponse.success("小说生成任务已启动，共 " + chapters + " 章");
    }

    @GetMapping("/chapters")
    public ResultResponse<IPage<?>> getChapters(@RequestParam Long id,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return ResultResponse.success(chapterService.getChaptersByNovelId(id, page, size));
    }
}