package com.ai.digital.common.interceptor;

import com.ai.digital.common.annotation.Authorization;
import com.ai.digital.common.constants.Constants;
import com.ai.digital.common.response.CurrentSysUserPojo;
import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.common.utils.IPHelper;
import com.ai.digital.common.utils.JsonTools;
import com.ai.digital.common.utils.SessionUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.io.PrintWriter;
import java.lang.reflect.Method;

/**
 * 自定义拦截器，判断此次请求是否有权限
 */
@Slf4j
@Component
public class AuthorizationInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Method method = handlerMethod.getMethod();
        // 方法无 @Authorization 注解，放行
        if (method.getAnnotation(Authorization.class) == null) {
            return true;
        }
        CurrentSysUserPojo currentUser = SessionUtils.getCurrentUser();
        if (currentUser == null) {
            // 返回 JSON 格式的 401
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JsonTools.obj2json(ResultResponse.fail("会话已失效，请重新登录")));
            return false;
        }
        // 特殊角色放行：超级管理员 或 ADH 来源
        if (Constants.SOURCEMODE_ADH.equalsIgnoreCase(currentUser.getSourceMode()) ||
                (currentUser.getSuperAdmin() != null && currentUser.getSuperAdmin() == 1)) {
            return true;
        }
        // 记录访问日志（确保 username 不含敏感信息）
        log.info("用户:{}, IP:{}, 请求:{}", currentUser.getUsername(), IPHelper.getRequestIp(request), request.getRequestURI());
        return true;
    }

    @Override
    public void postHandle(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }

    /**
     * 返回输出json
     *
     * @param response response
     * @param status   status
     * @param result   result
     */
    private static void out(jakarta.servlet.http.HttpServletResponse response, Integer status, String result) {
        if (status != null) {
            response.setStatus(status);
        }
        try (PrintWriter writer = response.getWriter()) {
            writer.write(result);
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

}
