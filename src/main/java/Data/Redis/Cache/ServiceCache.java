package Data.Redis.Cache;

import Data.Redis.Serializers.JsonServiceSerializer;
import model.Service;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.params.SetParams;

import java.util.Optional;

public class ServiceCache {
    private final RedisClient redisClient;
    private final JsonServiceSerializer serializer;
    private final int ttlSeconds;

    public ServiceCache(RedisClient redisClient, int ttlSeconds) {
        this.redisClient = redisClient;
        this.serializer = new JsonServiceSerializer();
        this.ttlSeconds = ttlSeconds;
    }

    private String createKey(Integer id) {
        return "service:" + id;
    }

    public void put(Service service) {
        String key = createKey(service.getId());
        String json = serializer.serialize(service);

        redisClient.set(key, json, SetParams.setParams().ex(ttlSeconds));
    }

    public Optional<Service> get(Integer id) {
        String key = createKey(id);
        String json = redisClient.get(key);

        if (json == null) {
            return Optional.empty();
        }

        return Optional.of(serializer.deserialize(json));
    }

    public void invalidate(Integer id) {
        redisClient.del(createKey(id));
    }


}
