package com.ai.digital.service.ainovel.v2.impl;

import com.ai.digital.entity.ainovel.v2.CharacterState;
import com.ai.digital.mapper.ainovel.v2.CharacterStateMapper;
import com.ai.digital.service.ainovel.v2.CharacterStateService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CharacterStateServiceImpl  extends ServiceImpl<CharacterStateMapper, CharacterState>  implements CharacterStateService {

    @Override
    public List<CharacterState> listByChapter(Long chapterId) {
        return lambdaQuery()
                .eq(CharacterState::getChapterId, chapterId)
                .list();
    }

    @Override
    public List<CharacterState> listLatestByNovel(Long novelId) {
        return lambdaQuery()
                .eq(CharacterState::getNovelId, novelId)
                .orderByDesc(CharacterState::getChapterId)
                .list();
    }
}
