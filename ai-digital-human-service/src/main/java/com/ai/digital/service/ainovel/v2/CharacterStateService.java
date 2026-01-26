package com.ai.digital.service.ainovel.v2;


import com.ai.digital.entity.ainovel.v2.CharacterState;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface CharacterStateService extends IService<CharacterState> {

    /**
     * 查询某一章的角色状态
     */
    List<CharacterState> listByChapter(Long chapterId);

    /**
     * 查询小说当前最新角色状态（给下一章用）
     */
    List<CharacterState> listLatestByNovel(Long novelId);

}
