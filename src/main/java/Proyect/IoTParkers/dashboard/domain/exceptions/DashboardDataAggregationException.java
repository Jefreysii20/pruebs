package Proyect.IoTParkers.dashboard.domain.exceptions;

/**
 * Exception thrown when there's an error aggregating data from multiple bounded contexts
 */
public class DashboardDataAggregationException extends RuntimeException {
    public DashboardDataAggregationException(String message) {
        super("Dashboard data aggregation error: " + message);
    }

    public DashboardDataAggregationException(String message, Throwable cause) {
        super("Dashboard data aggregation error: " + message, cause);
    }
}
