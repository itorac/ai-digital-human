package com.ai.digital.entity.ainovel.v1;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_db.novel")
public class Novel {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String author;

    private String genre;

    private String status; // draft, generating, completed

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

}