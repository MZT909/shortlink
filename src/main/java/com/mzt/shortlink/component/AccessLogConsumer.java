package com.mzt.shortlink.component;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 访问日志消费者：通过 Redis Stream 异步消费访问记录，统计 PV / UV
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccessLogConsumer {

    public static final String STREAM_KEY = "shortlink:stream:access";
    private static final String GROUP = "stats-group";
    private static final String CONSUMER_NAME = "consumer-1";

    private final StringRedisTemplate redisTemplate;

    @PostConstruct
    public void initGroup() {
        try {
            // 从 Stream 头部创建消费者组，MKSTREAM 表示 Stream 不存在时自动创建
            redisTemplate.opsForStream().createGroup(STREAM_KEY, ReadOffset.from("0"), GROUP);
        } catch (Exception e) {
            log.info("消费组已存在：{}", e.getMessage());
        }
    }

    /**
     * 每秒拉取一批访问日志并更新统计指标
     */
    @Scheduled(fixedDelay = 1000)
    public void consume() {
        try {
            StreamOperations<String, Object, Object> streamOps = redisTemplate.opsForStream();
            List<MapRecord<String, Object, Object>> records = streamOps.read(
                    Consumer.from(GROUP, CONSUMER_NAME),
                    StreamReadOptions.empty().count(50),
                    StreamOffset.create(STREAM_KEY, ReadOffset.lastConsumed()));
            if (records == null || records.isEmpty()) {
                return;
            }

            for (MapRecord<String, Object, Object> record : records) {
                Map<Object, Object> value = record.getValue();
                Object code = value.get("code");
                Object ip = value.get("ip");
                if (code == null) {
                    continue;
                }
                // PV：直接自增计数器
                redisTemplate.opsForValue().increment("shortlink:pv:" + code);
                // UV：使用 HyperLogLog 做基数统计（存在很小误差，但非常省内存）
                redisTemplate.opsForHyperLogLog().add("shortlink:uv:" + code, ip == null ? "unknown" : ip.toString());
            }

            // 处理完成后手动 ACK，避免消息被重复消费
            for (MapRecord<String, Object, Object> record : records) {
                streamOps.acknowledge(STREAM_KEY, GROUP, record.getId());
            }
        } catch (Exception e) {
            log.warn("消费访问日志失败：{}", e.getMessage());
        }
    }
}
