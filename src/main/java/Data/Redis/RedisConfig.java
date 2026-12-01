package Data.Redis;

import redis.clients.jedis.RedisClient;
import redis.clients.jedis.DefaultJedisClientConfig;

public class RedisConfig implements AutoCloseable {

    private final RedisClient redisClient;

    public RedisConfig(String host, int port) {
        redisClient = RedisClient.builder()
                .hostAndPort(host, port)
                .clientConfig(
                        DefaultJedisClientConfig.builder()
                                .connectionTimeoutMillis(300)
                                .socketTimeoutMillis(300)
                                .build())
                .build();
    }

    public RedisClient getRedisClient() {
        return redisClient;
    }

    @Override
    public void close() {
        redisClient.close();
    }
}