package com.ai.digital.common.interceptor;

import com.ai.digital.common.constants.Constants;
import com.ai.digital.common.redis.RedisService;
import com.ai.digital.common.utils.JWTUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    //sesssion会话，单位是秒，默认三小时
    private final static Long tokenExpire = 10800L;

    @Autowired
    private RedisService redisService;


    @Override
    public boolean preHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) throws Exception {
        // 1. 非 Controller 方法直接放行（如静态资源）
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        // 2. 获取 Token（从 Header）
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid Authorization header");
            sendErrorResponse(response, "Missing or invalid Authorization header");
            return false;
        }
        String token = authHeader.substring(7); // 去掉 "Bearer "
        // 3. 验证 JWT
        try {
            Claims claims = JWTUtils.parse(token); // 返回解析后的 Claims
            String claimsSubject = claims.getSubject();
            log.info("====>>>>>>>>>claimsSubject===={}", claimsSubject);
            String[] currentUserArray;
            String currentUserRedisKey;
            // 目前 sdg 与 pub-auth 的登录是两磁用户体系， 是通过 Jwt的subject 不同的 分隔符区分的，所以，需要在网关侧修改
            if (claimsSubject.indexOf(Constants.SPLIT_STRING) > 0) {
                currentUserArray = claimsSubject.split(Constants.SPLIT_STRING);
                currentUserRedisKey = Constants.CURRENTUSER_KEY_PREFIX + currentUserArray[1];
            } else {
                currentUserArray = claimsSubject.split(Constants.SPLIT_STRING);
                currentUserRedisKey = Constants.CURRENTUSER_KEY_PREFIX + currentUserArray[1];
            }
            if (redisService.hasKey(currentUserRedisKey)) {
                MutableHttpServletRequest wrappedRequest = new MutableHttpServletRequest(request);
                String currentUser = redisService.get(currentUserRedisKey).toString();
                currentUser = URLEncoder.encode(currentUser, StandardCharsets.UTF_8);
                wrappedRequest.addHeader(Constants.CURRENTUSERINFO, currentUser);
                redisService.expire(currentUserRedisKey, tokenExpire, TimeUnit.SECONDS);
                log.error(":::::JWT 认证 session 刷新currentUser:::::{}", currentUserRedisKey);
                return true;
            } else {
                //当 redis 中的key 超时或者不存在，则认为当前用户已超时
                log.error("----session it time out--redis token key={} jwt token:::::{}", currentUserRedisKey, redisService.get(currentUserRedisKey));
                return false;
            }
        } catch (Exception e) {
            log.error("Invalid or expired e:{}  token:{}", e.getMessage(), token);
            sendErrorResponse(response, "Invalid or expired token:" + e.getMessage());
            return false;
        }
    }

    private void sendErrorResponse(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        writer.write("""
                {"code":401,"message":"%s","data":null}
                """.formatted(message));
        writer.flush();
    }
}