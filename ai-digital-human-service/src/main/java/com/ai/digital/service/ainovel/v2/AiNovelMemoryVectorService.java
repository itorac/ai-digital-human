package com.ai.digital.service.ainovel.v2;

import com.ai.digital.entity.ainovel.v2.AiNovelMemoryVector;
import com.ai.digital.mapper.ainovel.v2.AiNovelMemoryVectorMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiNovelMemoryVectorService {

    @Autowired
    private AiNovelMemoryVectorMapper aiNovelMemoryVectorMapper;

    /**
     * 根据当前章节内容，检索最相关的长期记忆
     * H2 阶段：用 like + limit 简化实现
     */
    public List<AiNovelMemoryVector> searchRelevantMemory(Long novelId, String query) {
        return aiNovelMemoryVectorMapper.selectList(
                new LambdaQueryWrapper<AiNovelMemoryVector>()
                        .eq(AiNovelMemoryVector::getNovelId, novelId)
                        .like(AiNovelMemoryVector::getContent, query)
                        .last("limit 5")
        );
    }
}
