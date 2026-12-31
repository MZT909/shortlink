package com.mzt.shortlink.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 短链服务配置，对应 application.yml 中的 shortlink 前缀
 */
@Data
@Component
@ConfigurationProperties(prefix = "shortlink")
public class ShortlinkProperties {

    /** 短链接访问域名 */
    private String domain = "http://localhost:8080";

    /** 允许调用的 API Token 列表 */
    private List<String> apiTokens = new ArrayList<>();

    /** 限流配置 */
    private RateLimit rateLimit = new RateLimit();

    @Data
    public static class RateLimit {
        /** 窗口内最大请求数 */
        private int maxRequests = 10;
        /** 窗口时长（秒） */
        private long windowSeconds = 60;
    }
}
