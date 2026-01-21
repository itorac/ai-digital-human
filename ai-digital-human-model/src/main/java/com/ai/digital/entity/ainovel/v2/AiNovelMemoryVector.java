package com.ai.digital.entity.ainovel.v2;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("novel_db.novel_memory_vector")
public class AiNovelMemoryVector {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long novelId;

    private String memoryType;

    private String content;

    private String embedding; // JSON

    private LocalDateTime createdAt;
}
