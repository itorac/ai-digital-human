package com.ai.digital.dto.order;
import lombok.Data;

@Data
public class OrderResponse {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 用户id
     */
    private Long userId;


    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 更新时间
     */
    private String updatedAt;
}