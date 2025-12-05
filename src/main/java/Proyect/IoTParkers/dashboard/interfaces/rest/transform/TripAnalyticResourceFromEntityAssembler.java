package Proyect.IoTParkers.dashboard.interfaces.rest.transform;

import Proyect.IoTParkers.dashboard.domain.model.aggregates.TripAnalytic;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.TripAnalyticResource;

/**
 * Assembler to transform TripAnalytic entity to TripAnalyticResource DTO
 */
public class TripAnalyticResourceFromEntityAssembler {
    
    public static TripAnalyticResource toResourceFromEntity(TripAnalytic entity) {
        return new TripAnalyticResource(
                entity.getTripId(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getOrigin(),
                entity.getDestination(),
                entity.getVehiclePlate(),
                entity.getDriverName(),
                entity.getCargoType(),
                entity.getStatus(),
                entity.getDistance(),
                entity.getAlertIds()
        );
    }
}
