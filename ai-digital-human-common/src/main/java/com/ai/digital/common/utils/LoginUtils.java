package com.ai.digital.common.utils;

import lombok.Data;
import org.springframework.stereotype.Component;


@Data
@Component
public class LoginUtils {

    /**
     * 发件人邮箱地址
     */
    private String fromEmail;

    /**
     * 用户名
     */
    private String username;

    /**
     * 邮箱密码--需要加密
     */
    private String password;

    /**
     * 邮箱的smtp服务器
     */
    private String smtpServer;

    private long tokenExpire;

    private Long exTime=30L;

    /**
     * 在配置文件中配置原图存放路径
     */
    private String authCaptchaPath="/image/";

    private int authSliceDiffLimit;

    /**
     * 修改手机号
     */
    private String smsTelTemplateId;
    /**
     * 修改密码
     */
    private String smsPwdTemplateId;
}
