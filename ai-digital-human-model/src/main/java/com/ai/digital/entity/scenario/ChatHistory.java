package com.ai.digital.entity.scenario;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_db.chat_history")
public class ChatHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long characterId;

    private Long scenarioId;

    private String role; // 'user' 或 'ai'

    private String content;

    private LocalDateTime createdAt;
}