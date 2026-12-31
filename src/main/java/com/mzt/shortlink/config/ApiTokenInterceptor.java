package com.mzt.shortlink.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mzt.shortlink.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * API Token 校验拦截器：请求头必须携带有效的 X-API-Token
 */
@Component
@RequiredArgsConstructor
public class ApiTokenInterceptor implements HandlerInterceptor {

    public static final String TOKEN_HEADER = "X-API-Token";

    private final ShortlinkProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader(TOKEN_HEADER);
        if (!StringUtils.hasText(token) || !properties.getApiTokens().contains(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getOutputStream().write(
                    objectMapper.writeValueAsString(Result.error(401, "无效的 API Token"))
                            .getBytes(StandardCharsets.UTF_8));
            return false;
        }
        return true;
    }
}
