package Data.Redis;

import redis.clients.jedis.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class RedisConfig implements AutoCloseable {
    private final JedisPooled client;
    private final int ttlSeconds;

    public RedisConfig(String propertiesFile) {
        Properties props = loadProperties(propertiesFile);

        String host = required(props, "redis.host");
        int port = Integer.parseInt(required(props, "redis.port"));
        int timeoutMs = Integer.parseInt(required(props, "redis.timeoutMs"));
        this.ttlSeconds = Integer.parseInt(required(props, "redis.ttlSeconds"));

        JedisClientConfig clientConfig = DefaultJedisClientConfig.builder()
                .connectionTimeoutMillis(timeoutMs)
                .socketTimeoutMillis(timeoutMs)
                .build();

        this.client = new JedisPooled(new HostAndPort(host, port), clientConfig);
    }

    private Properties loadProperties(String fileName) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                throw new IllegalStateException("Nie znaleziono pliku konfiguracyjnego: " + fileName);
            }
            Properties props = new Properties();
            props.load(input);
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("Nie udało się wczytać pliku: " + fileName, e);
        }
    }

    private static String required(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Brak klucza " + key + " w pliku konfiguracyjnym");
        }
        return value.trim();
    }

    public JedisPooled getClient() {
        return client;
    }

    public int getTtlSeconds() {
        return ttlSeconds;
    }

    @Override
    public void close() {
        client.close();
    }
}