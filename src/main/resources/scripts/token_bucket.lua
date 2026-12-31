local key = KEYS[1]

local capacity = tonumber(ARGV[1])
local refillRate = tonumber(ARGV[2])

-- Use Redis server time
local time = redis.call('TIME')
local now = tonumber(time[1]) * 1000
          + math.floor(tonumber(time[2]) / 1000)

-- Read existing bucket state
local bucket = redis.call(
    'HMGET', key, 'tokens', 'timestamp'
)

local tokens = tonumber(bucket[1])
local lastRefill = tonumber(bucket[2])

-- Initialize a new bucket
if tokens == nil then
    tokens = capacity
    lastRefill = now
end

-- Calculate elapsed time
local elapsed = math.max(0, now - lastRefill) / 1000

-- Refill tokens based on elapsed time
tokens = math.min(
    capacity,
    tokens + elapsed * refillRate
)

local allowed = 0
local retryAfter = 0

-- Consume one token
if tokens >= 1 then
    tokens = tokens - 1
    allowed = 1
else
    retryAfter = math.ceil(
        (1 - tokens) / refillRate
    )
end

-- Save updated state
redis.call(
    'HSET', key,
    'tokens', tostring(tokens),
    'timestamp', tostring(math.max(now, lastRefill))
)

-- Remove inactive buckets after sufficient idle time
local ttl = math.max(
    1,
    math.ceil(capacity / refillRate) * 2
)

redis.call('EXPIRE', key, ttl)

return {
    allowed,
    math.floor(tokens),
    retryAfter
}