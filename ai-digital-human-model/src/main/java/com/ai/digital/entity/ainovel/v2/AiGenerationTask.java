package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.generation_task")
public class AiGenerationTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long novelId;

    private Long chapterId;

    private String taskType;

    private String status;

    private Integer retryCount;

    private String errorMessage;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
