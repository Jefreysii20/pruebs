package Proyect.IoTParkers.dashboard.domain.exceptions;

/**
 * Exception thrown when a trip analytic is not found in the dashboard context
 */
public class TripAnalyticNotFoundException extends RuntimeException {
    public TripAnalyticNotFoundException(Long tripId) {
        super("Trip analytic with trip ID " + tripId + " not found in dashboard analytics");
    }
}
