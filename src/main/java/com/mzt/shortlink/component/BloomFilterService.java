package com.mzt.shortlink.component;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 基于 Redis Bitmap 的布隆过滤器
 * <p>
 * 用途：防止缓存穿透。查询数据库前先用布隆过滤器判断短码是否可能存在，
 * 不存在则直接返回，避免无效请求打到数据库。
 */
@Component
@RequiredArgsConstructor
public class BloomFilterService {

    private static final String BLOOM_KEY = "shortlink:bloom";
    /** 位数组大小：2^24 位，约占 2MB 内存 */
    private static final int BIT_SIZE = 1 << 24;
    /** 哈希函数个数 */
    private static final int HASH_TIMES = 3;

    private final StringRedisTemplate redisTemplate;

    public void add(String value) {
        for (long offset : hashOffsets(value)) {
            redisTemplate.opsForValue().setBit(BLOOM_KEY, offset, true);
        }
    }

    public boolean mightContain(String value) {
        for (long offset : hashOffsets(value)) {
            Boolean bit = redisTemplate.opsForValue().getBit(BLOOM_KEY, offset);
            if (!Boolean.TRUE.equals(bit)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 对 value 做 MD5，取前 12 个字节生成 3 个哈希位置
     */
    private long[] hashOffsets(String value) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] bytes = md5.digest(value.getBytes(StandardCharsets.UTF_8));
            long[] offsets = new long[HASH_TIMES];
            for (int i = 0; i < HASH_TIMES; i++) {
                int h = ((bytes[i * 4] & 0xff) << 24)
                        | ((bytes[i * 4 + 1] & 0xff) << 16)
                        | ((bytes[i * 4 + 2] & 0xff) << 8)
                        | (bytes[i * 4 + 3] & 0xff);
                offsets[i] = Math.floorMod(h, BIT_SIZE);
            }
            return offsets;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前环境不支持 MD5", e);
        }
    }
}
