package com.ai.digital.dto.user;
import lombok.Data;

@Data
public class SysUserRequest {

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
     * 再次输入的密码
     */
    private String confirmPassword;

    /**
     * 邮箱
     */
    private String email;
}
