package com.ai.digital.common.interceptor;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

@Slf4j
@Configuration
public class WebTraceConfig implements WebMvcConfigurer {

    @Autowired
    private LogTraceInterceptor logTraceInterceptor;

    @Autowired
    private AuthorizationInterceptor authorizationInterceptor;

    @Autowired
    private JwtAuthInterceptor jwtAuthInterceptor;

    @Autowired
    private Environment env;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(logTraceInterceptor).addPathPatterns("/**");
        //开发期间暂时不启用,生产需要启用
        if (!StrUtil.equalsAnyIgnoreCase(activeProfile,"dev","test")) {
            registry.addInterceptor(jwtAuthInterceptor).addPathPatterns("/**").excludePathPatterns("/user/login", "/user/logout", "/user/slide", "/user/init", "/user/create", "/user/id/**");
            registry.addInterceptor(authorizationInterceptor).addPathPatterns("/**");
        }
    }

}
