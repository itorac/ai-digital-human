package com.ai.digital.service.ainovel.v2;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.entity.ainovel.v2.AiChapterContentVersion;
import com.ai.digital.entity.ainovel.v2.AiNovelMemory;
import com.ai.digital.mapper.ainovel.v2.AiChapterContentVersionMapper;
import com.ai.digital.mapper.ainovel.v2.AiNovelMemoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AiNovelMemoryService {

    @Autowired
    private AiNovelMemoryMapper memoryMapper;

    @Autowired
    private AiChapterContentVersionMapper versionMapper;

    @Autowired
    private DigitalHumanService llmService;

    @Transactional
    public void compressMemory(Long novelId, int untilChapter) {
        List<AiChapterContentVersion> versions =
                versionMapper.selectList(
                        new LambdaQueryWrapper<AiChapterContentVersion>()
                                .inSql(AiChapterContentVersion::getChapterId,
                                        "SELECT id FROM chapter " +
                                                "WHERE novel_id = " + novelId +
                                                " AND chapter_number <= " + untilChapter)
                );

        if (versions.isEmpty()) {
            return;
        }

        String fullText = versions.stream()
                .map(AiChapterContentVersion::getContent)
                .collect(Collectors.joining("\n"));
        String summaryPrompt = """
                请将下面小说内容压缩成 500 字以内的剧情摘要，
                要保留：
                1. 关键人物
                2. 重要事件
                3. 人物关系变化
                
                小说内容：
                """ + fullText;

        String summary = llmService.generateResponse(summaryPrompt);
        AiNovelMemory memory = new AiNovelMemory();
        memory.setNovelId(novelId);
        memory.setMemoryType("summary");
        memory.setContent(summary);
        memoryMapper.insert(memory);
        log.info("Memory compressed for novel {}, chapter <= {}", novelId, untilChapter);
    }
}
