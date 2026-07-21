package com.pedropsy.cinesearchai.cache;

import java.time.Duration;
import java.util.Optional;

/**
 * Abstraction for storing TMDb responses in Redis before reaching the external API.
 */
public interface MovieCacheService {

    <T> Optional<T> get(String key, Class<T> type);

    void put(String key, Object value, Duration ttl);
}
