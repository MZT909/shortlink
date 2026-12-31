package com.mzt.shortlink.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mzt.shortlink.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.UUID;

/**
 * 滑动窗口限流拦截器：基于 Redis ZSet + Lua 脚本实现
 */
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final DefaultRedisScript<Long> RATE_LIMIT_SCRIPT = new DefaultRedisScript<>();

    static {
        RATE_LIMIT_SCRIPT.setLocation(new ClassPathResource("lua/sliding_window.lua"));
        RATE_LIMIT_SCRIPT.setResultType(Long.class);
    }

    private final StringRedisTemplate redisTemplate;
    private final ShortlinkProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只对创建短链的接口限流
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader(ApiTokenInterceptor.TOKEN_HEADER);
        String limitKey = "shortlink:ratelimit:" + (StringUtils.hasText(token) ? token : request.getRemoteAddr());
        long now = System.currentTimeMillis();
        long windowMillis = properties.getRateLimit().getWindowSeconds() * 1000;
        String member = now + ":" + UUID.randomUUID();

        Long allowed = redisTemplate.execute(RATE_LIMIT_SCRIPT, Collections.singletonList(limitKey),
                String.valueOf(properties.getRateLimit().getMaxRequests()),
                String.valueOf(windowMillis),
                String.valueOf(now),
                member);

        if (allowed == null || allowed == 0L) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getOutputStream().write(
                    objectMapper.writeValueAsString(Result.error(429, "请求过于频繁，请稍后再试"))
                            .getBytes(StandardCharsets.UTF_8));
            return false;
        }
        return true;
    }
}
