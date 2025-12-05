package Proyect.IoTParkers.dashboard.interfaces.rest.resources;

/**
 * Location Resource
 * Nested object for alert location data
 */
public record LocationResource(
        Double latitude,
        Double longitude,
        String address
) {
}
