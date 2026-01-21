package com.ai.digital.service.ainovel.v2;


import com.ai.digital.api.DigitalHumanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AiPromptEvaluationService {

    @Autowired
    private DigitalHumanService llmService;

    public int evaluate(String contentA, String contentB) {
        String evalPrompt = """
                下面是同一章节的两个版本，请从以下维度判断哪个更好：
                
                1. 剧情连贯性
                2. 文笔流畅度
                3. 人物一致性
                4. 吸引力
                
                只返回 A 或 B，不要解释。
                
                【版本A】
                %s
                
                【版本B】
                %s
                """.formatted(contentA, contentB);
        String result = llmService.generateResponse(evalPrompt).trim();
        return "A".equalsIgnoreCase(result) ? 1 : 2;
    }
}
