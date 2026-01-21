package com.ai.digital.service.ainovel.v2;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.entity.ainovel.v2.AiChapterQualityScore;
import com.ai.digital.mapper.ainovel.v2.AiChapterQualityScoreMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AiChapterQualityService {


    @Autowired
    private DigitalHumanService llmService;

    @Autowired
    private AiChapterQualityScoreMapper scoreMapper;

    public void aiScore(Long chapterVersionId, String content) {
        if (chapterVersionId == null) {
            throw new IllegalArgumentException("chapterVersionId must not be null");
        }
        String prompt = """
                请从以下维度对小说章节打分（0-100）：
                1. 剧情连贯性
                2. 人物一致性
                3. 文笔流畅度
                4. 吸引力
                只返回一个整数分数，不要解释。
                
                章节内容：
                """ + content;
        String raw = llmService.generateResponse(prompt);

        int score = extractScoreSafely(raw);

        // ===== 幂等处理：一个版本只一条评分 =====
        AiChapterQualityScore qs = scoreMapper.selectOne(
                new LambdaQueryWrapper<AiChapterQualityScore>()
                        .eq(AiChapterQualityScore::getChapterVersionId, chapterVersionId)
        );

        if (qs == null) {
            qs = new AiChapterQualityScore();
            qs.setChapterVersionId(chapterVersionId);
            qs.setAiScore(score);
            qs.setFinalScore(score);
            scoreMapper.insert(qs);
        } else {
            qs.setAiScore(score);
            qs.setFinalScore(
                    qs.getHumanScore() != null ? qs.getHumanScore() : score
            );
            scoreMapper.updateById(qs);
        }
    }

    private int extractScoreSafely(String raw) {
        if (raw == null) {
            return 60; // 兜底
        }
        Matcher matcher = Pattern.compile("\\b(\\d{1,3})\\b").matcher(raw);
        if (matcher.find()) {
            int score = Integer.parseInt(matcher.group(1));
            if (score >= 0 && score <= 100) {
                return score;
            }
        }

        // LLM 抽风兜底
        return 60;
    }

}
