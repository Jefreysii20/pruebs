package Proyect.IoTParkers.dashboard.domain.services;

import Proyect.IoTParkers.dashboard.domain.model.aggregates.AlertAnalytic;
import Proyect.IoTParkers.dashboard.domain.model.aggregates.TripAnalytic;
import Proyect.IoTParkers.dashboard.domain.model.entities.MonthlyIncidentSummary;
import Proyect.IoTParkers.dashboard.domain.model.queries.*;

import java.util.List;
import java.util.Optional;

/**
 * Dashboard Query Service Interface
 * Defines operations for retrieving aggregated analytics data
 */
public interface DashboardQueryService {
    
    /**
     * Retrieves all trip analytics
     */
    List<TripAnalytic> handle(GetAllTripsAnalyticsQuery query);
    
    /**
     * Retrieves a specific trip analytic by trip ID
     */
    Optional<TripAnalytic> handle(GetTripAnalyticByIdQuery query);
    
    /**
     * Retrieves all alert analytics
     */
    List<AlertAnalytic> handle(GetAllAlertsAnalyticsQuery query);
    
    /**
     * Retrieves alert analytics filtered by trip ID
     */
    List<AlertAnalytic> handle(GetAlertsByTripIdQuery query);
    
    /**
     * Retrieves incidents grouped by month
     */
    List<MonthlyIncidentSummary> handle(GetIncidentsByMonthQuery query);
}
