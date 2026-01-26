package com.ai.digital.entity.scenario;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_db.emotion_state")
public class EmotionState {

    @TableId(value = "id", type = IdType.AUTO)  // 这个是主键
    private Long id;

    private Long userId;

    private Long characterId;

    /**
     * 情绪值 -100 ~ 100
     */
    private Integer emotionValue;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
