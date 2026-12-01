package Data.Redis;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import model.Service;

public class JsonServiceSerializer {

    private final Jsonb jsonb;
    private final ServiceRedisMapper mapper;

    public JsonServiceSerializer() {
        this.jsonb = JsonbBuilder.create();
        this.mapper = new ServiceRedisMapper();
    }

    public String serialize(Service service) {
        ServiceRedisDocument doc = mapper.toDocument(service);
        return jsonb.toJson(doc);
    }

    public Service deserialize(String json) {
        ServiceRedisDocument doc = jsonb.fromJson(json, ServiceRedisDocument.class);
        return mapper.toDomain(doc);
    }
}