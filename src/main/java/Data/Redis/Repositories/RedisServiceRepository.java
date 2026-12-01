package Data.Redis.Repositories;

import Data.Redis.Cache.ServiceCache;
import model.Service;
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
                serviceCache.invalidate(id);
            }
        }
    }

    @Override
    public void deleteById(Integer integer) {

    }

    @Override
    public Optional<Service> findById(Integer integer) {
        return Optional.empty();
    }

    @Override
    public List<Service> findAll() {
        return List.of();
    }

    @Override
    public List<Service> findByBasePrice(double basePrice) {
        return List.of();
    }
}
