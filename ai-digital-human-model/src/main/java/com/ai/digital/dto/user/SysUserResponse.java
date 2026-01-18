package com.ai.digital.dto.user;
import lombok.Data;

@Data
public class SysUserResponse {

    /**
     * 主键
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;


    /**
     * 中文名字
     */
    private String cnName;



    /**
     * 密码
     */
    private String password;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 更新时间
     */
    private String updatedAt;
}
