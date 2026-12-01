package Data.Redis;


import jakarta.json.bind.annotation.JsonbSubtype;
import jakarta.json.bind.annotation.JsonbTypeInfo;

@JsonbTypeInfo(key = "@type", value = {
        @JsonbSubtype(alias = "REPAIR", type = RepairServiceRedisDocument.class),
        @JsonbSubtype(alias = "DIAGNOSTIC", type = DiagnosticServiceRedisDocument.class)
})
public abstract class ServiceRedisDocument {

    private Integer id;

    private String description;
    private double basePrice;
    private long estimatedDurationMinutes;

    public ServiceRedisDocument() {
    }
    public Integer getId() { return id; }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public long getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }

    public void setEstimatedDurationMinutes(long estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }

}
