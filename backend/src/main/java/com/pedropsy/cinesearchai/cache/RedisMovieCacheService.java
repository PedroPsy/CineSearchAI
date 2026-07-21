package com.pedropsy.cinesearchai.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.Objects;

/**
 * Redis-backed cache implementation for movie search and details responses.
 */
@Service
@RequiredArgsConstructor
public class RedisMovieCacheService implements MovieCacheService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        String cachedValue = redisTemplate.opsForValue().get(Objects.requireNonNull(key));
        if (cachedValue == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(objectMapper.readValue(cachedValue, type));
        } catch (JsonProcessingException exception) {
            return Optional.empty();
        }
    }

    @Override
    public void put(String key, Object value, Duration ttl) {
        try {
            String serializedValue = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(
                    Objects.requireNonNull(key),
                    Objects.requireNonNull(serializedValue),
                    Objects.requireNonNull(ttl)
            );
        } catch (JsonProcessingException ignored) {
            // If serialization fails, the cache should not break the request flow.
        }
    }
}
