package com.ai.digital.service.scenario;

import com.ai.digital.entity.scenario.EmotionState;
import com.ai.digital.mapper.scenario.EmotionStateMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class EmotionService extends ServiceImpl<EmotionStateMapper, EmotionState> {

    public int getEmotionValue(Long userId, Long characterId) {
        EmotionState state = getOne(
                Wrappers.<EmotionState>lambdaQuery()
                        .eq(EmotionState::getUserId, userId)
                        .eq(EmotionState::getCharacterId, characterId)
        );
        return state != null ? state.getEmotionValue() : 0;
    }
}

