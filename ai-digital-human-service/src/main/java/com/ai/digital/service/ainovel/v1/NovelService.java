package com.ai.digital.service.ainovel.v1;

import com.ai.digital.entity.ainovel.v1.Novel;
import com.baomidou.mybatisplus.extension.service.IService;


public interface NovelService extends IService<Novel> {


    public void startGenerate(Long novelId, int totalChapters);

}