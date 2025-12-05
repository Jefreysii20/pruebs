package Proyect.IoTParkers.dashboard.interfaces.rest.transform;

import Proyect.IoTParkers.dashboard.domain.model.aggregates.AlertAnalytic;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.AlertAnalyticResource;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.LocationResource;

/**
 * Assembler to transform AlertAnalytic entity to AlertAnalyticResource DTO
 */
public class AlertAnalyticResourceFromEntityAssembler {
    
    public static AlertAnalyticResource toResourceFromEntity(AlertAnalytic entity) {
        // Transform location if present
        LocationResource locationResource = null;
        if (entity.getLocation() != null) {
            locationResource = new LocationResource(
                    entity.getLocation().getLatitude(),
                    entity.getLocation().getLongitude(),
                    entity.getLocation().getAddress()
            );
        }
        
        return new AlertAnalyticResource(
                entity.getAlertId(),
                entity.getTripId() != null ? String.valueOf(entity.getTripId()) : null,
                entity.getDeviceId(),
                entity.getVehiclePlate(),
                entity.getType(),
                entity.getSeverity().name(),
                entity.getTimestamp(),
                locationResource,
                entity.getSensorData(),
                entity.getResolved()
        );
    }
}
