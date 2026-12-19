local clientKey = KEYS[1]
local capacity = tonumber(ARGV[1]);
local refillPerSecond = tonumber(ARGV[2]);

local time = redis.call("TIME");
local seconds = tonumber(time[1]);
local micro = tonumber(time[2]);
local currSecond = seconds + micro / 1000000;

local pad = 60;
local ttl = Math.ceil((capacity / refillPerSecond)) + pad;

local tokensString = redis.call("HGET", clientKey, "tokens");
local lastRefillString = redis.call("HGET",clientKey, "lastRefill");

if not tokensString or not lastRefillString then
    redis.call("HSET", clientKey, "tokens", capacity - 1);
    redis.call("HSET", clientKey, "lastRefill", currSecond);
    
    redis.call("EXPIRE", clientKey, ttl);

    return "1" .. "\t" .. (capacity - 1) .. "\t" .. 0;
    
end

local lastRefill = tonumber(lastRefillString);
local tokens = tonumber(tokensString);

local elapsed = currSecond - lastRefill;
tokens = math.min(tokens + elapsed * refillPerSecond, capacity);

local allowed = 0;
local retryAfterMs = 0;

if tokens >= 1 then
    allowed = 1;
    tokens = tokens - 1;
else
    retryAfterMs = math.ceil((1 - tokens) / refillPerSecond * 1000);
end

redis.call("HSET", clientKey, "tokens", tokens);
redis.call("HSET", clientKey, "lastRefill", currSecond);

redis.call("EXPIRE", clientKey, ttl);

return allowed .. "\t" .. tokens .. "\t" .. retryAfterMs;