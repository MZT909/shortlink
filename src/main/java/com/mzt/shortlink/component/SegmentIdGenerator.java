package com.mzt.shortlink.component;

import com.mzt.shortlink.common.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 号段模式 ID 生成器
 * <p>
 * 每次从 Redis 一次性领取 STEP 个 ID 缓存在本地，用完后再次领取下一段，
 * 减少对 Redis 的访问次数，同时保证多实例部署时 ID 不重复。
 */
@Component
@RequiredArgsConstructor
public class SegmentIdGenerator {

    private static final String SEGMENT_KEY = "shortlink:segment:id";
    private static final long STEP = 1000L;

    private final StringRedisTemplate redisTemplate;

    private long current = 0;
    private long max = 0;

    public synchronized long nextId() {
        if (current >= max) {
            // INCRBY 返回当前号段的最大值，例如第一次返回 1000，当前实例可用 1~1000
            Long newMax = redisTemplate.opsForValue().increment(SEGMENT_KEY, STEP);
            if (newMax == null) {
                throw new BusinessException(500, "号段服务异常，无法生成 ID");
            }
            current = newMax - STEP + 1;
            max = newMax;
        }
        return current++;
    }
}
