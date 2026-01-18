package com.ai.digital.common.utils;

import com.ai.digital.common.constants.Constants;
import com.ai.digital.common.response.CurrentSysUserPojo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;


/**
 * 当前会话
 */
@Slf4j
public class SessionUtils {

    /**
     * 从请求头中获取当前用户信息（Base64 或 JSON 字符串）
     */
    public static CurrentSysUserPojo getCurrentUser() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                log.warn("Request attributes is null — not in a web request thread.");
                return null;
            }
            HttpServletRequest request = attrs.getRequest();
            String currentUserString = request.getHeader(Constants.CURRENTUSERINFO);
            if (currentUserString == null || currentUserString.trim().isEmpty()) {
                log.warn("currentUserString is null");
                return null;
            }
            currentUserString = URLDecoder.decode(currentUserString, StandardCharsets.UTF_8);
            return JsonTools.json2obj(currentUserString, CurrentSysUserPojo.class);
        } catch (Exception e) {
            log.error("Failed to parse current user from header", e);
            return null;
        }
    }

    /**
     * 向 Session 中存入属性
     */
    public static void set(String key, Object value) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            throw new IllegalStateException("Cannot access session: not in a web request context.");
        }
        HttpSession session = attrs.getRequest().getSession(); // 自动创建 session
        session.setAttribute(key, value);
    }

    /**
     * 从 Session 中获取属性
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String key, Class<T> clazz) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpSession session = attrs.getRequest().getSession(false); // 不自动创建 session
        if (session == null) {
            return null;
        }
        return (T) session.getAttribute(key);
    }
}