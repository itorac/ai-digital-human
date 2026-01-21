package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.novel")
public class AiNovelMeta {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String genre;

    private String author;

    private String outline;

    private Integer targetChapters;

    private Integer currentChapters;

    private Integer currentWordCount;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
