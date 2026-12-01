package Data.Redis.Cache;

import Data.Redis.RedisConfig;
import model.DiagnosticService;
import model.RepairService;
import model.Service;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.RedisClient;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ServiceCacheTest {
    private static RedisConfig redisConfig;
    private static RedisClient redisClient;
    private static ServiceCache serviceCache;

    @BeforeAll
    static void setup() {
        redisConfig = new RedisConfig("redis.properties");
        redisClient = redisConfig.getRedisClient();
        serviceCache = new ServiceCache(redisClient, 60);
    }

    @AfterEach
    void cleanUp() {
        redisClient.del("service:9001", "service:9002");
    }

    @AfterAll
    static void close() {
        redisConfig.close();
    }

    @Test
    void putShouldStoreServiceInRedisTest() {
        Service service = new RepairService(9001, "Wymiana opon", 120.0,
                Duration.ofMinutes(40), true, false, false);

        serviceCache.put(service);

        String json = redisClient.get("service:9001");
        assertNotNull(json);
        assertTrue(json.contains("\"@type\":\"REPAIR\""));
        assertTrue(redisClient.ttl("service:9001") > 0);
    }

    @Test
    void getShouldReturnStoredServiceTest() {
        Service service = new DiagnosticService(9002, "Diagnostyka hamulców", 80.0,
                Duration.ofMinutes(20), false, false, true);
        serviceCache.put(service);

        Optional<Service> result = serviceCache.get(9002);

        assertTrue(result.isPresent());
        assertInstanceOf(DiagnosticService.class, result.get());
        assertEquals(9002, result.get().getId());
        assertEquals("Diagnostyka hamulców", result.get().getDescription());
        assertEquals(80.0, result.get().getBasePrice());
        assertEquals(Duration.ofMinutes(20), result.get().getEstimatedTime());
        assertTrue(((DiagnosticService) result.get()).isCheckBrake());
    }

    @Test
    void getShouldReturnEmptyWhenServiceNotInCacheTest() {
        assertTrue(serviceCache.get(9001).isEmpty());
    }

    @Test
    void invalidateShouldRemoveServiceFromRedisTest() {
        Service service = new RepairService(9001, "Wymiana opon", 120.0,
                Duration.ofMinutes(40), true, false, false);
        serviceCache.put(service);

        serviceCache.invalidate(9001);

        assertNull(redisClient.get("service:9001"));
        assertTrue(serviceCache.get(9001).isEmpty());
    }
}