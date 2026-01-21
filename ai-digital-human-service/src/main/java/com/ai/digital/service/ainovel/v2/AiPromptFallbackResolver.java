package com.ai.digital.service.ainovel.v2;

import org.springframework.stereotype.Service;

@Service
public class AiPromptFallbackResolver {

    public String fallback(String basePrompt, int retryCount) {
        return switch (retryCount) {
            case 0 -> basePrompt;
            case 1 -> basePrompt.replace("【长期记忆】{{memory}}", "");
            case 2 -> """
                    请写一章小说，剧情承接前文，字数 1500 左右。
                    """ + basePrompt;
            default -> """
                    写一章网络小说正文，要求通顺即可。
                    """;
        };
    }
}
