local setKey = KEYS[1]
local windowMs = tonumber(ARGV[1]);
local member = ARGV[2]
local limit = tonumber(ARGV[3]);

local time = redis.call("TIME");
local seconds = tonumber(time[1]);
local micro = tonumber(time[2]);

local present = (seconds * 1000) + math.floor(micro / 1000);
local past = present - windowMs;

redis.call("ZREMRANGEBYSCORE", setKey, "-inf", "(" .. past);

local count = redis.call("ZCARD",setKey);
local retryMs = 0;
local allowed = 0;

if (count >= limit) then
    retryMs =  tonumber(redis.call("ZRANGE", setKey, 0, 0, "WITHSCORES")[2]) + windowMs - present + 1;
    allowed = 0;
else
    redis.call("ZADD", setKey, present, member);
    allowed = 1;
end
            
local pad = 10;
local expireIn = math.ceil(windowMs / 1000) + pad;
redis.call("EXPIRE" ,setKey, expireIn);

return allowed .. "\t" .. math.max(0, limit - count - 1) .. "\t" .. retryMs