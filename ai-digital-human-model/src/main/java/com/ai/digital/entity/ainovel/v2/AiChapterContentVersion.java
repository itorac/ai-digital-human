package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.chapter_content_version")
public class AiChapterContentVersion {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long chapterId;

    private String modelName;

    private Long promptTemplateId;

    private Integer version;

    private String content;

    private Integer wordCount;

    private String status;

    private LocalDateTime createdAt;
}
