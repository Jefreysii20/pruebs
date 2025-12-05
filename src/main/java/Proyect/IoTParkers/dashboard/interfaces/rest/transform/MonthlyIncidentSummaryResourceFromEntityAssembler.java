package Proyect.IoTParkers.dashboard.interfaces.rest.transform;

import Proyect.IoTParkers.dashboard.domain.model.entities.MonthlyIncidentSummary;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.MonthlyIncidentSummaryResource;

import java.util.stream.Collectors;

/**
 * Assembler to transform MonthlyIncidentSummary entity to MonthlyIncidentSummaryResource DTO
 */
public class MonthlyIncidentSummaryResourceFromEntityAssembler {
    
    public static MonthlyIncidentSummaryResource toResourceFromEntity(MonthlyIncidentSummary entity) {
        return new MonthlyIncidentSummaryResource(
                null,
                entity.getMonth(),
                entity.getYear(),
                entity.getTemperatureIncidents(),
                entity.getMovementIncidents(),
                entity.getTotalIncidents(),
                entity.getIncidents().stream()
                        .map(IncidentDetailResourceFromEntityAssembler::toResourceFromEntity)
                        .collect(Collectors.toList())
        );
    }
}
