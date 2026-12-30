-- Redis Lua 脚本：原子性抢单
-- 功能：检查任务状态，如果可抢则更新为已抢状态
-- 参数：KEYS[1] = task:{taskId}, ARGV[1] = hunterId
-- 返回：1=成功, 0=失败（已被抢或不存在）

local taskKey = KEYS[1]
local hunterId = ARGV[1]

-- 检查任务是否存在
if redis.call('EXISTS', taskKey) == 0 then
    return 0  -- 任务不存在
end

-- 获取当前任务状态
local status = redis.call('HGET', taskKey, 'status')

-- 检查是否为待抢状态（0表示待抢）
if status == '0' then
    -- 原子性更新：设置状态为进行中（1），设置接单人
    redis.call('HSET', taskKey, 'status', '1')
    redis.call('HSET', taskKey, 'hunterId', hunterId)
    redis.call('HSET', taskKey, 'grabTime', ARGV[2])  -- 抢单时间
    return 1  -- 抢单成功
else
    return 0  -- 已被抢或状态不对
end
