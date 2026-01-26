package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.chapter_summary")
public class ChapterSummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long chapterId;

    /** 章节摘要 */
    private String summary;

    /** 关键事件（JSON） */
    private String keyEvents;

    /** 角色状态（JSON） */
    private String characterStates;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
