package com.mzt.shortlink.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mzt.shortlink.common.BusinessException;
import com.mzt.shortlink.component.AccessLogConsumer;
import com.mzt.shortlink.component.BloomFilterService;
import com.mzt.shortlink.component.SegmentIdGenerator;
import com.mzt.shortlink.config.ShortlinkProperties;
import com.mzt.shortlink.dto.CreateShortLinkRequest;
import com.mzt.shortlink.dto.CreateShortLinkResponse;
import com.mzt.shortlink.dto.StatsVO;
import com.mzt.shortlink.entity.ShortLink;
import com.mzt.shortlink.mapper.ShortLinkMapper;
import com.mzt.shortlink.util.Base62Util;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 短链核心服务：生成短链、解析跳转、访问统计
 */
@Service
@RequiredArgsConstructor
public class ShortLinkService {

    private static final String CODE_CACHE_PREFIX = "shortlink:code:";
    private static final String PV_KEY_PREFIX = "shortlink:pv:";
    private static final String UV_KEY_PREFIX = "shortlink:uv:";
    private static final Duration REDIS_CACHE_TTL = Duration.ofHours(24);

    private final ShortLinkMapper shortLinkMapper;
    private final SegmentIdGenerator segmentIdGenerator;
    private final BloomFilterService bloomFilterService;
    private final StringRedisTemplate redisTemplate;
    private final ShortlinkProperties properties;

    /** 本地一级缓存：Caffeine，最多缓存 1 万条，写入 5 分钟后过期 */
    private final Cache<String, String> localCache = Caffeine.newBuilder()
            .maximumSize(10000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    /**
     * 创建短链接：号段模式生成 ID -> Base62 编码得到短码 -> 写入数据库和缓存
     */
    public CreateShortLinkResponse create(CreateShortLinkRequest request) {
        long id = segmentIdGenerator.nextId();
        String shortCode = Base62Util.encode(id);

        ShortLink link = new ShortLink();
        link.setId(id);
        link.setShortCode(shortCode);
        link.setOriginalUrl(request.getOriginalUrl());
        link.setCreateTime(LocalDateTime.now());
        shortLinkMapper.insert(link);

        // 写入 Redis 缓存和布隆过滤器，后续跳转可以直接命中
        redisTemplate.opsForValue().set(CODE_CACHE_PREFIX + shortCode, request.getOriginalUrl(), REDIS_CACHE_TTL);
        bloomFilterService.add(shortCode);

        return new CreateShortLinkResponse(shortCode, properties.getDomain() + "/" + shortCode, request.getOriginalUrl());
    }

    /**
     * 根据短码解析原始链接
     * 查询链路：Caffeine 本地缓存 -> Redis 缓存 -> 布隆过滤器 -> MySQL
     */
    public String resolve(String shortCode) {
        // 1. 本地缓存
        String url = localCache.getIfPresent(shortCode);
        if (StringUtils.hasText(url)) {
            return url;
        }

        // 2. Redis 缓存
        url = redisTemplate.opsForValue().get(CODE_CACHE_PREFIX + shortCode);
        if (StringUtils.hasText(url)) {
            localCache.put(shortCode, url);
            return url;
        }

        // 3. 布隆过滤器：判断短码是否可能存在，不存在直接返回，防止缓存穿透
        if (!bloomFilterService.mightContain(shortCode)) {
            return null;
        }

        // 4. 查询数据库并回填缓存
        ShortLink link = shortLinkMapper.selectOne(
                new LambdaQueryWrapper<ShortLink>().eq(ShortLink::getShortCode, shortCode));
        if (link == null) {
            return null;
        }
        redisTemplate.opsForValue().set(CODE_CACHE_PREFIX + shortCode, link.getOriginalUrl(), REDIS_CACHE_TTL);
        localCache.put(shortCode, link.getOriginalUrl());
        return link.getOriginalUrl();
    }

    /**
     * 记录一次访问：写入 Redis Stream，由消费者异步统计 PV / UV
     */
    public void recordAccess(String shortCode, String ip) {
        Map<String, String> fields = new HashMap<>();
        fields.put("code", shortCode);
        fields.put("ip", ip);
        redisTemplate.opsForStream().add(AccessLogConsumer.STREAM_KEY, fields);
    }

    /**
     * 查询短链访问统计
     */
    public StatsVO stats(String shortCode) {
        ShortLink link = shortLinkMapper.selectOne(
                new LambdaQueryWrapper<ShortLink>().eq(ShortLink::getShortCode, shortCode));
        if (link == null) {
            throw new BusinessException(404, "短链接不存在");
        }

        long pv = 0L;
        String pvValue = redisTemplate.opsForValue().get(PV_KEY_PREFIX + shortCode);
        if (StringUtils.hasText(pvValue)) {
            pv = Long.parseLong(pvValue);
        }
        Long uv = redisTemplate.opsForHyperLogLog().size(UV_KEY_PREFIX + shortCode);
        return new StatsVO(shortCode, pv, uv == null ? 0L : uv);
    }
}
