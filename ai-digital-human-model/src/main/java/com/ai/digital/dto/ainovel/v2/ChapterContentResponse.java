package com.ai.digital.dto.ainovel.v2;

import lombok.Data;

@Data
public class ChapterContentResponse {

    private Long chapterId;

    private Integer chapterNumber;

    private String title;

    private String content;

    private Integer wordCount;
}
