package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.chapter")
public class AiNovelChapter {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long novelId;

    private Integer chapterNumber;

    private String title;

    private Long latestVersionId;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
