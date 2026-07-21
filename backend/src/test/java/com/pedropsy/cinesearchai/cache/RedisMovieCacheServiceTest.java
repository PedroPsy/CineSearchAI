package com.pedropsy.cinesearchai.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.lang.NonNull;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RedisMovieCacheServiceTest {

    private final FakeStringRedisTemplate redisTemplate = new FakeStringRedisTemplate();
    private final FakeObjectMapper objectMapper = new FakeObjectMapper();

    private RedisMovieCacheService service;

    @BeforeEach
    void setUp() {
        service = new RedisMovieCacheService(redisTemplate, objectMapper);
    }

    @Test
    void getReturnsDeserializedValueWhenCacheHit() throws Exception {
        MovieSummaryResponse expected = new MovieSummaryResponse(
                7L,
                "Seven",
                "Seven",
                "Overview",
                "/poster.jpg",
                "/backdrop.jpg",
                8.2,
                1500,
                "1995-09-22",
                List.of("80"),
                false,
                "en",
                90.5
        );
        objectMapper.readValueResult = expected;
        redisTemplate.valueOperations.values.put("movie:7", "{\"id\":7}");

        Optional<MovieSummaryResponse> result = service.get("movie:7", MovieSummaryResponse.class);

        assertThat(result).containsSame(expected);
        assertThat(redisTemplate.valueOperations.lastGetKey).isEqualTo("movie:7");
    }

    @Test
    void getReturnsEmptyWhenCacheMiss() {
        Optional<MovieSummaryResponse> result = service.get("movie:7", MovieSummaryResponse.class);

        assertThat(result).isEmpty();
        assertThat(redisTemplate.valueOperations.lastGetKey).isEqualTo("movie:7");
    }

    @Test
    void getReturnsEmptyWhenJsonCannotBeParsed() throws Exception {
        redisTemplate.valueOperations.values.put("movie:7", "not-valid-json");
        objectMapper.readValueFailure = new JsonProcessingException("bad json") {
        };

        Optional<MovieSummaryResponse> result = service.get("movie:7", MovieSummaryResponse.class);

        assertThat(result).isEmpty();
    }

    @Test
    void putSerializesValueAndStoresItWithTtl() throws Exception {
        MovieSummaryResponse response = new MovieSummaryResponse(
                7L,
                "Seven",
                "Seven",
                "Overview",
                null,
                null,
                8.2,
                1500,
                null,
                List.of(),
                false,
                "en",
                90.5
        );
        Duration ttl = Duration.ofMinutes(15);
        objectMapper.writeValueResult = "{\"id\":7}";

        service.put("movie:7", response, ttl);

        assertThat(redisTemplate.valueOperations.lastSetKey).isEqualTo("movie:7");
        assertThat(redisTemplate.valueOperations.lastSetValue).isEqualTo("{\"id\":7}");
        assertThat(redisTemplate.valueOperations.lastSetTtl).isEqualTo(ttl);
    }

    @Test
    void putSkipsRedisWriteWhenSerializationFails() throws Exception {
        objectMapper.writeValueFailure = new JsonProcessingException("boom") {
        };

        service.put("movie:7", new MovieSummaryResponse(7L, "Seven", "Seven", "Overview", null, null, 8.2, 1500, null, List.of(), false, "en", 90.5), Duration.ofMinutes(15));

        assertThat(redisTemplate.valueOperations.lastSetKey).isNull();
        assertThat(redisTemplate.valueOperations.lastSetValue).isNull();
        assertThat(redisTemplate.valueOperations.lastSetTtl).isNull();
    }

    private static final class FakeStringRedisTemplate extends StringRedisTemplate {

        private final RecordingValueOperations valueOperations = new RecordingValueOperations();
        private final @NonNull ValueOperations<String, String> proxy = valueOperations.createProxy();

        @Override
        public @NonNull ValueOperations<String, String> opsForValue() {
            return proxy;
        }
    }

    private static final class RecordingValueOperations implements InvocationHandler {

        private final Map<String, String> values = new HashMap<>();
        private String lastGetKey;
        private String lastSetKey;
        private String lastSetValue;
        private Duration lastSetTtl;

        @SuppressWarnings({"unchecked", "null"})
        private @NonNull ValueOperations<String, String> createProxy() {
            return (ValueOperations<String, String>) Proxy.newProxyInstance(
                    ValueOperations.class.getClassLoader(),
                    new Class<?>[] { ValueOperations.class },
                    this
            );
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "get" -> {
                    lastGetKey = String.valueOf(args[0]);
                    yield values.get(args[0]);
                }
                case "set" -> {
                    lastSetKey = String.valueOf(args[0]);
                    lastSetValue = String.valueOf(args[1]);
                    if (args.length > 2 && args[2] instanceof Duration timeout) {
                        lastSetTtl = timeout;
                    }
                    yield null;
                }
                default -> defaultReturn(method.getReturnType());
            };
        }

        private Object defaultReturn(Class<?> returnType) {
            if (returnType == boolean.class || returnType == Boolean.class) {
                return false;
            }
            if (returnType == long.class || returnType == Long.class) {
                return 0L;
            }
            if (returnType == int.class || returnType == Integer.class) {
                return 0;
            }
            if (returnType == double.class || returnType == Double.class) {
                return 0.0d;
            }
            return null;
        }
    }

    private static final class FakeObjectMapper extends ObjectMapper {

        private MovieSummaryResponse readValueResult;
        private JsonProcessingException readValueFailure;
        private String writeValueResult;
        private JsonProcessingException writeValueFailure;

        @Override
        public <T> T readValue(String content, Class<T> valueType) throws JsonProcessingException {
            if (readValueFailure != null) {
                throw readValueFailure;
            }
            return valueType.cast(readValueResult);
        }

        @Override
        public String writeValueAsString(Object value) throws JsonProcessingException {
            if (writeValueFailure != null) {
                throw writeValueFailure;
            }
            return writeValueResult;
        }
    }
}
