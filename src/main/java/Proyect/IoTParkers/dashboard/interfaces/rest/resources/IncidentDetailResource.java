package Proyect.IoTParkers.dashboard.interfaces.rest.resources;

import java.time.Instant;

/**
 * Incident Detail Resource
 * Individual incident within monthly summary
 */
public record IncidentDetailResource(
        Instant timestamp,
        String vehiclePlate,
        String deviceId,
        String type
) {
}
