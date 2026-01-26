package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.character_state")
public class CharacterState {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long novelId;

    private Long chapterId;

    private String characterName;

    /** 情绪 */
    private String mood;

    /** 目标 */
    private String goal;

    /** 关系变化 */
    private String relationship;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
