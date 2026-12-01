package Data.Redis.Repositories;

import Data.Redis.Cache.ServiceCache;
import model.Service;
import redis.clients.jedis.exceptions.JedisException;
import repositories.ServiceRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class RedisServiceRepository implements ServiceRepository {

    private final ServiceRepository repository;
    private final ServiceCache serviceCache;
    private final Set<Integer> pendingInvalidations = new HashSet<>();

    public RedisServiceRepository(ServiceRepository repository, ServiceCache serviceCache) {
        this.repository = repository;
        this.serviceCache = serviceCache;
    }


    @Override
    public synchronized Service save(Service service) {
        Integer id = service.getId();

        try {
            Service savedService = repository.save(service);
            id = savedService.getId();

            return savedService;

        } finally {
            if (id != null) {
                invalidateCache(id);
            }
        }
    }

    @Override
    public synchronized void deleteById(Integer id) {
        try {
            repository.deleteById(id);
        } finally {
            invalidateCache(id);
        }
    }

    @Override
    public synchronized Optional<Service> findById(Integer id) {

        if (pendingInvalidations.contains(id)) {
            if (!invalidateCache(id)) {
                return repository.findById(id);
            }
        }

        try {
            Optional<Service> cachedService = serviceCache.get(id);

            if (cachedService.isPresent()) {
                return cachedService;
            }

        } catch (JedisException e) {
            return repository.findById(id);
        }

        Optional<Service> service = repository.findById(id);

        try {
            service.ifPresent(serviceCache::put);
        } catch (JedisException e) {
            // Redis niedostępny, zwracamy dane z MongoDB
        }

        return service;
    }

    @Override
    public List<Service> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Service> findByBasePrice(double basePrice) {
        return repository.findByBasePrice(basePrice);
    }

    public synchronized boolean invalidateCache(Integer id) {
        try {
            serviceCache.invalidate(id);
            pendingInvalidations.remove(id);
            return true;

        } catch (JedisException e) {
            pendingInvalidations.add(id);
            return false;
        }
    }
}
