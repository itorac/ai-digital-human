package com.ai.digital.service.ainovel.v2;

import com.ai.digital.dto.ainovel.v2.AiPrompt;
import com.ai.digital.entity.ainovel.v2.AiPromptTemplate;
import com.ai.digital.mapper.ainovel.v2.AiPromptTemplateMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AiPromptResolver {

    @Autowired
    private AiPromptTemplateMapper promptMapper;

    public AiPrompt resolve(String scene) {
        AiPromptTemplate tpl = promptMapper.selectOne(
                new LambdaQueryWrapper<AiPromptTemplate>()
                        .eq(AiPromptTemplate::getScene, scene)
                        .eq(AiPromptTemplate::getEnabled, true)
                        .orderByDesc(AiPromptTemplate::getVersion)
                        .last("limit 1")
        );

        if (tpl != null) {
            return new AiPrompt(tpl.getId(), tpl.getTemplate());
        }

        // ====== 兜底默认 Prompt ======
        return new AiPrompt(0L, defaultChapterPrompt());
    }

    private String defaultChapterPrompt() {
        return """
        你是一位专业的网络小说作家。

        小说标题：《{{novel_title}}》

        【小说总大纲】
        {{outline}}

        【长期记忆】
        {{memory}}

        请撰写第 {{chapter_number}} 章正文，要求：
        1. 剧情承接前文，不重复已发生事件
        2. 人物性格、世界观保持一致
        3. 偏网络小说风格，有节奏、有冲突
        4. 字数 2000 字左右
        5. 不要出现“本章完”“未完待续”

        直接输出正文，不要解释。
        """;
    }
}
