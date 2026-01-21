package com.ai.digital.entity.ainovel.v1;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_db.chapter")
public class Chapter {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long novelId;

    private Integer chapterNumber;

    private String title;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String content; // MyBatis-Plus 自动处理 CLOB

    private Integer wordCount;

    private String status; // pending, generating, completed, failed

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}