package com.ai.digital.service.ainovel;

import com.ai.digital.entity.ainovel.Novel;
import com.baomidou.mybatisplus.extension.service.IService;


public interface NovelService extends IService<Novel> {


    public void startGenerate(Long novelId, int totalChapters);

}