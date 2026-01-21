package com.ai.digital.dto.ainovel.v2;

import lombok.Data;

@Data
public class CreateNovelRequest {

    private String title;

    private String genre;

    private String author;

    /** 故事大纲，可为空 */
    private String outline;

    /** 目标章节数（可选） */
    private Integer targetChapters;
}
