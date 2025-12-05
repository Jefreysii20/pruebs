package Proyect.IoTParkers.dashboard.interfaces.rest.resources;

import java.util.List;

/**
 * Monthly Incident Summary Resource
 * Matches exact JSON structure from frontend fake API
 */
public record MonthlyIncidentSummaryResource(
        Long id,
        String month,
        Integer year,
        Integer temperatureIncidents,
        Integer movementIncidents,
        Integer totalIncidents,
        List<IncidentDetailResource> incidents
) {
}
