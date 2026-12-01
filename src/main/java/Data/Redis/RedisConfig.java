package Data.Redis;

import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class RedisConfig implements AutoCloseable {

    private final RedisClient redisClient;
    private final int ttlSeconds;

    public RedisConfig(String propertiesFile) {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(propertiesFile)) {
            props.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Nie udało się wczytać pliku: " + propertiesFile, e);
        }

        String host = props.getProperty("redis.host");
        int port = Integer.parseInt(props.getProperty("redis.port"));
        int timeoutMs = Integer.parseInt(props.getProperty("redis.timeoutMs"));
        this.ttlSeconds = Integer.parseInt(props.getProperty("redis.ttlSeconds"));

        redisClient = RedisClient.builder()
                .hostAndPort(host, port)
                .clientConfig(
                        DefaultJedisClientConfig.builder()
                                .connectionTimeoutMillis(timeoutMs)
                                .socketTimeoutMillis(timeoutMs)
                                .build())
                .build();
    }

    public RedisClient getRedisClient() {
        return redisClient;
    }

    public int getTtlSeconds() {
        return ttlSeconds;
    }

    @Override
    public void close() {
        redisClient.close();
    }
}