package com.ai.digital.service.ainovel.v2;

import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.entity.ainovel.v2.AiNovelMemoryVector;
import com.ai.digital.mapper.ainovel.v2.AiNovelMemoryVectorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AiEmbeddingService {


    @Autowired
    private DigitalHumanService llmService;

    @Autowired
    private AiNovelMemoryVectorMapper aiNovelMemoryVectorMapper;

    public void store(Long novelId, String type, String text) {
        String embedding = llmService.embedding(text); // 你已有 or 后续补
        AiNovelMemoryVector v = new AiNovelMemoryVector();
        v.setNovelId(novelId);
        v.setMemoryType(type);
        v.setContent(text);
        v.setEmbedding(embedding);
        aiNovelMemoryVectorMapper.insert(v);
    }
}
