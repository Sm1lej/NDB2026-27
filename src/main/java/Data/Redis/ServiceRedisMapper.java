package Data.Redis;

import model.DiagnosticService;
import model.RepairService;
import model.Service;

import java.time.Duration;

public class ServiceRedisMapper {

    public Service toDomain(ServiceRedisDocument doc) {
        if (doc == null) {
            return null;
        }

        Duration duration = Duration.ofMinutes(doc.getEstimatedDurationMinutes());

        if (doc instanceof RepairServiceRedisDocument repair) {
            return new RepairService(
                    repair.getId(),
                    repair.getDescription(),
                    repair.getBasePrice(),
                    duration,
                    repair.isChangeTires(),
                    repair.isFillFluids(),
                    repair.isFixBrakeSystem()
            );
        }

        if (doc instanceof DiagnosticServiceRedisDocument diagnostic) {
            return new DiagnosticService(
                    diagnostic.getId(),
                    diagnostic.getDescription(),
                    diagnostic.getBasePrice(),
                    duration,
                    diagnostic.isCheckTires(),
                    diagnostic.isCheckFluids(),
                    diagnostic.isCheckBrake()
            );
        }

        throw new IllegalArgumentException("Nieznany typ dokumentu usługi: " + doc.getClass().getName());
    }

    public ServiceRedisDocument toDocument(Service service) {
        if (service == null) {
            return null;
        }

        ServiceRedisDocument doc;

        if (service instanceof RepairService repair) {
            RepairServiceRedisDocument repairDoc = new RepairServiceRedisDocument();
            repairDoc.setChangeTires(repair.isChangeTires());
            repairDoc.setFillFluids(repair.isFillFluids());
            repairDoc.setFixBrakeSystem(repair.isFixBrakeSystem());
            doc = repairDoc;
        } else if (service instanceof DiagnosticService diagnostic) {
            DiagnosticServiceRedisDocument diagnosticDoc = new DiagnosticServiceRedisDocument();
            diagnosticDoc.setCheckTires(diagnostic.isCheckTires());
            diagnosticDoc.setCheckFluids(diagnostic.isCheckFluids());
            diagnosticDoc.setCheckBrake(diagnostic.isCheckBrake());
            doc = diagnosticDoc;
        } else {
            throw new IllegalArgumentException("Nieznany typ usługi: " + service.getClass().getName());
        }

        doc.setId(service.getId());
        doc.setDescription(service.getDescription());
        doc.setBasePrice(service.getBasePrice());
        doc.setEstimatedDurationMinutes(service.getEstimatedTime().toMinutes());

        return doc;
    }
}