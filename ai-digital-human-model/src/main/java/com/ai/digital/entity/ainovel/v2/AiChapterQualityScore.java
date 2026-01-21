package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.chapter_quality_score")
public class AiChapterQualityScore {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("chapter_version_id")
    private Long chapterVersionId;

    private Integer aiScore;

    private Integer humanScore;

    private Integer finalScore;

    private String comment;

    private LocalDateTime createdAt;
}
