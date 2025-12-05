package Proyect.IoTParkers.dashboard.domain.model.queries;

/**
 * Query to retrieve alerts analytics filtered by trip ID
 */
public record GetAlertsByTripIdQuery(Long tripId) {
}
