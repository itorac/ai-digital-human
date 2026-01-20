package com.ai.digital.controller.ainovel;
import com.ai.digital.entity.ainovel.Novel;
import com.ai.digital.service.ainovel.ChapterService;
import com.ai.digital.service.ainovel.NovelService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/novels")
public class NovelController {


    @Autowired
    private NovelService novelService;

    @Autowired
    private ChapterService chapterService;

    @PostMapping
    public Novel create(@RequestBody Novel novel) {
        novel.setStatus("completed");
        novelService.save(novel);
        return novel;
    }

    @PostMapping("/generate")
    public String generate(@RequestParam Long id,
                           @RequestParam(defaultValue = "100") int chapters) {
        novelService.startGenerate(id, chapters);
        return "小说生成任务已启动，共 " + chapters + " 章";
    }

    @GetMapping("/chapters")
    public IPage<?> getChapters(@RequestParam Long id,
                                @RequestParam(defaultValue = "1") int page,
                                @RequestParam(defaultValue = "10") int size) {
        return chapterService.getChaptersByNovelId(id, page, size);
    }
}