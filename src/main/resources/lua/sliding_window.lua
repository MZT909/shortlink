-- 滑动窗口限流脚本
-- KEYS[1]：限流 key（如 shortlink:ratelimit:token）
-- ARGV[1]：窗口内最大请求数
-- ARGV[2]：窗口长度（毫秒）
-- ARGV[3]：当前时间戳（毫秒）
-- ARGV[4]：本次请求的唯一标识（时间戳 + 随机数）
-- 返回 1 表示放行，0 表示被限流

local key = KEYS[1]
local limit = tonumber(ARGV[1])
local window = tonumber(ARGV[2])
local now = tonumber(ARGV[3])
local member = ARGV[4]

-- 1. 移除窗口外的历史请求记录
redis.call('ZREMRANGEBYSCORE', key, 0, now - window)
-- 2. 统计窗口内的请求数量
local count = redis.call('ZCARD', key)
if count < limit then
    -- 3. 未超过阈值：记录本次请求并放行
    redis.call('ZADD', key, now, member)
    redis.call('PEXPIRE', key, window)
    return 1
end
return 0
