--基本的逻辑:进行批量的扣减操作
-- KEYS:各座位类型的的key
-- ARGV:各座位类型的数量

--1.校验阶段
for i=1, #KEYS do
    --1.1当该键不存在则直接进行返回
    if redis.call('exists', KEYS[i]) == 0 then
        return -1
    end
    --1.2 进行获取当前可用的座位数量和需要的数量
    local current = tonumber(redis.call('get', KEYS[i]))
    local need= tonumber(ARGV[i])
    --1.3 如果需要的数量大于可用的数量则直接返回
    if current < need then
        return -100 - i  --第i个座位类型不足
    end
end
--2.扣减阶段
for i=1, #KEYS do
    redis.call('decrby', KEYS[i], tonumber(ARGV[i]))
end

return 0