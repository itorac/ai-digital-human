package com.ai.digital.common.response;

import lombok.Data;

@Data
public class CurrentSysUserPojo {


    /**
     * 根token
     */
    private String rootToken;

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
     * 是否为管理员
     */
    private Integer superAdmin;


    /**
     * 系统来源
     */
    private String sourceMode;

}
