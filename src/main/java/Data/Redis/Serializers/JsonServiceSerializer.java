package Data.Redis.Serializers;

import Data.MongoDB.documents.ServiceDocument;
import Data.MongoDB.mappers.ServiceMapper;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import model.Service;

public class  JsonServiceSerializer {

    private final Jsonb jsonb;
    private final ServiceMapper mapper;

    public JsonServiceSerializer() {
        this.jsonb = JsonbBuilder.create();
        this.mapper = new ServiceMapper();
    }

    public String serialize(Service service) {
        ServiceDocument doc = mapper.toDocument(service);
        return jsonb.toJson(doc);
    }

    public Service deserialize(String json) {
        ServiceDocument doc = jsonb.fromJson(json, ServiceDocument.class);
        return mapper.toDomain(doc);
    }
}