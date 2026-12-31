package com.mzt.shortlink.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final ApiTokenInterceptor apiTokenInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 所有 /api/** 接口都需要携带 API Token
        registry.addInterceptor(apiTokenInterceptor).addPathPatterns("/api/**");
        // 创建短链接口额外做滑动窗口限流
        registry.addInterceptor(rateLimitInterceptor).addPathPatterns("/api/shortlinks");
    }
}
