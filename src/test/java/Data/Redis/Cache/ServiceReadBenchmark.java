package Data.Redis.Cache;

import Data.MongoDB.MongoConfig;
import Data.MongoDB.mappers.ServiceMapper;
import Data.MongoDB.repositories.MongoServiceRepository;
import Data.Redis.RedisConfig;
import Data.Redis.Repositories.RedisServiceRepository;
import model.RepairService;
import model.Service;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import repositories.ServiceRepository;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class ServiceReadBenchmark {

    @State(Scope.Benchmark)
    public static class Repos {
        MongoConfig mongoConfig;
        RedisConfig redisConfig;
        ServiceRepository mongoRepo;
        RedisServiceRepository cachedRepo;
        Integer serviceId;

        @Setup(Level.Trial)
        public void setup() {
            mongoConfig = new MongoConfig("mongodb://mongo1:27017,mongo2:27018,mongo3:27019/"
                    + "?replicaSet=rs0&retryWrites=true");
            redisConfig = new RedisConfig("redis.properties");

            mongoRepo = new MongoServiceRepository(mongoConfig.getDatabase(), new ServiceMapper());
            ServiceCache cache = new ServiceCache(redisConfig.getRedisClient(), redisConfig.getTtlSeconds());
            cachedRepo = new RedisServiceRepository(mongoRepo, cache);

            Service service = cachedRepo.save(new RepairService("Benchmark", 100.0,
                    Duration.ofMinutes(30), true, true, false));
            serviceId = service.getId();
            cachedRepo.findById(serviceId);
        }

        @TearDown(Level.Trial)
        public void tearDown() {
            cachedRepo.deleteById(serviceId);
            redisConfig.close();
            mongoConfig.close();
        }
    }

    @State(Scope.Benchmark)
    public static class EmptyCache {

        @Setup(Level.Invocation)
        public void invalidate(Repos repos) {
            repos.cachedRepo.invalidateCache(repos.serviceId);
        }
    }

    @Benchmark
    public Optional<Service> mongoRead(Repos repos) {
        return repos.mongoRepo.findById(repos.serviceId);
    }

    @Benchmark
    public Optional<Service> cacheHit(Repos repos) {
        return repos.cachedRepo.findById(repos.serviceId);
    }

    @Benchmark
    public Optional<Service> cacheMiss(Repos repos, EmptyCache emptyCache) {
        return repos.cachedRepo.findById(repos.serviceId);
    }

    static void main() throws RunnerException {
        Options options = new OptionsBuilder()
                .include(ServiceReadBenchmark.class.getSimpleName())
                .build();
        new Runner(options).run();
    }
}