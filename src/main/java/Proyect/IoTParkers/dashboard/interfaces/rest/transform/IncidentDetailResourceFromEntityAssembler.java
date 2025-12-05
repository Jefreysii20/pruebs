package Proyect.IoTParkers.dashboard.interfaces.rest.transform;

import Proyect.IoTParkers.dashboard.domain.model.entities.IncidentDetail;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.IncidentDetailResource;

/**
 * Assembler to transform IncidentDetail entity to IncidentDetailResource DTO
 */
public class IncidentDetailResourceFromEntityAssembler {
    
    public static IncidentDetailResource toResourceFromEntity(IncidentDetail entity) {
        return new IncidentDetailResource(
                entity.getTimestamp(),
                entity.getVehiclePlate(),
                entity.getDeviceId(),
                entity.getType()
        );
    }
}
