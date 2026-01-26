package com.ai.digital.entity.scenario;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_db.lover_character")
public class LoverCharacter {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;

    private String gender;

    private String personality;

    private String description;

    private LocalDateTime createdAt;
}