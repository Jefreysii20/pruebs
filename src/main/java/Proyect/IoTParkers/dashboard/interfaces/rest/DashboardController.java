package Proyect.IoTParkers.dashboard.interfaces.rest;

import Proyect.IoTParkers.dashboard.domain.exceptions.TripAnalyticNotFoundException;
import Proyect.IoTParkers.dashboard.domain.model.aggregates.AlertAnalytic;
import Proyect.IoTParkers.dashboard.domain.model.aggregates.TripAnalytic;
import Proyect.IoTParkers.dashboard.domain.model.entities.MonthlyIncidentSummary;
import Proyect.IoTParkers.dashboard.domain.model.queries.*;
import Proyect.IoTParkers.dashboard.domain.services.DashboardQueryService;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.AlertAnalyticResource;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.MonthlyIncidentSummaryResource;
import Proyect.IoTParkers.dashboard.interfaces.rest.resources.TripAnalyticResource;
import Proyect.IoTParkers.dashboard.interfaces.rest.transform.AlertAnalyticResourceFromEntityAssembler;
import Proyect.IoTParkers.dashboard.interfaces.rest.transform.MonthlyIncidentSummaryResourceFromEntityAssembler;
import Proyect.IoTParkers.dashboard.interfaces.rest.transform.TripAnalyticResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Dashboard REST Controller
 * Provides analytics endpoints for the dashboard frontend
 * Replaces the JSON Server fake API with real backend implementation
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Dashboard Analytics", description = "Analytics endpoints for dashboard visualization")
public class DashboardController {

    private final DashboardQueryService dashboardQueryService;

    @Operation(
            summary = "Get all trip analytics",
            description = "Retrieves comprehensive analytics data for all trips including vehicle, driver, alerts, and cargo information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved trip analytics",
                    content = @Content(schema = @Schema(implementation = TripAnalyticResource.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error - failed to aggregate data",
                    content = @Content)
    })
    @GetMapping("/trips")
    public ResponseEntity<List<TripAnalyticResource>> getAllTripsAnalytics() {
        log.info("GET /api/v1/analytics/trips - Fetching all trip analytics");
        
        try {
            List<TripAnalytic> tripAnalytics = dashboardQueryService.handle(new GetAllTripsAnalyticsQuery());
            log.info("Retrieved {} TripAnalytic entities from database", tripAnalytics.size());
            
            List<TripAnalyticResource> resources = tripAnalytics.stream()
                    .map(entity -> {
                        log.info("Mapping entity: tripId={}, startDate={}, endDate={}, origin={}, destination={}, vehiclePlate={}, driverName={}, cargoType={}, status={}, distance={}", 
                                entity.getTripId(), entity.getStartDate(), entity.getEndDate(), 
                                entity.getOrigin(), entity.getDestination(), entity.getVehiclePlate(), 
                                entity.getDriverName(), entity.getCargoType(), entity.getStatus(), entity.getDistance());
                        return TripAnalyticResourceFromEntityAssembler.toResourceFromEntity(entity);
                    })
                    .collect(Collectors.toList());
            
            log.info("Successfully mapped {} trip analytics to resources", resources.size());
            resources.forEach(r -> log.info("Resource: id={}, startDate={}, endDate={}, vehiclePlate={}", r.id(), r.startDate(), r.endDate(), r.vehiclePlate()));
            
            return ResponseEntity.ok(resources);
            
        } catch (Exception e) {
            log.error("Error retrieving trip analytics", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
            summary = "Get trip analytics by ID",
            description = "Retrieves detailed analytics data for a specific trip by its ID"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved trip analytic",
                    content = @Content(schema = @Schema(implementation = TripAnalyticResource.class))),
            @ApiResponse(responseCode = "404", description = "Trip not found",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content)
    })
    @GetMapping("/trips/{id}")
    public ResponseEntity<TripAnalyticResource> getTripAnalyticById(
            @Parameter(description = "Trip ID", required = true)
            @PathVariable("id") Long tripId) {
        log.info("GET /api/v1/analytics/trips/{} - Fetching trip analytic", tripId);
        
        try {
            return dashboardQueryService.handle(new GetTripAnalyticByIdQuery(tripId))
                    .map(TripAnalyticResourceFromEntityAssembler::toResourceFromEntity)
                    .map(resource -> {
                        log.info("Successfully retrieved trip analytic for trip {}", tripId);
                        return ResponseEntity.ok(resource);
                    })
                    .orElseGet(() -> {
                        log.warn("Trip analytic not found for trip {}", tripId);
                        return ResponseEntity.notFound().build();
                    });
                    
        } catch (TripAnalyticNotFoundException e) {
            log.warn("Trip {} not found", tripId);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error retrieving trip analytic for trip {}", tripId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
            summary = "Get all alert analytics",
            description = "Retrieves comprehensive analytics data for all alerts including location, severity, sensor data, and associated trip information. Optionally filter by trip ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved alert analytics",
                    content = @Content(schema = @Schema(implementation = AlertAnalyticResource.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content)
    })
    @GetMapping("/alerts")
    public ResponseEntity<List<AlertAnalyticResource>> getAlertsAnalytics(
            @Parameter(description = "Optional trip ID to filter alerts by specific trip")
            @RequestParam(value = "tripId", required = false) Long tripId) {
        
        if (tripId != null) {
            log.info("GET /api/v1/analytics/alerts?tripId={} - Fetching alerts for trip", tripId);
        } else {
            log.info("GET /api/v1/analytics/alerts - Fetching all alert analytics");
        }
        
        try {
            List<AlertAnalytic> alertAnalytics;
            
            if (tripId != null) {
                // Filter alerts by trip ID
                alertAnalytics = dashboardQueryService.handle(new GetAlertsByTripIdQuery(tripId));
            } else {
                // Get all alerts
                alertAnalytics = dashboardQueryService.handle(new GetAllAlertsAnalyticsQuery());
            }
            
            List<AlertAnalyticResource> resources = alertAnalytics.stream()
                    .map(AlertAnalyticResourceFromEntityAssembler::toResourceFromEntity)
                    .collect(Collectors.toList());
            
            log.info("Successfully retrieved {} alert analytics", resources.size());
            return ResponseEntity.ok(resources);
            
        } catch (Exception e) {
            log.error("Error retrieving alert analytics", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
            summary = "Get incidents grouped by month",
            description = "Retrieves incident statistics aggregated by month and year, including temperature and movement incident counts with detailed incident information"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved monthly incident summaries",
                    content = @Content(schema = @Schema(implementation = MonthlyIncidentSummaryResource.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content)
    })
    @GetMapping("/incidents-by-month")
    public ResponseEntity<List<MonthlyIncidentSummaryResource>> getIncidentsByMonth() {
        log.info("GET /api/v1/analytics/incidents-by-month - Fetching monthly incident summaries");
        
        try {
            List<MonthlyIncidentSummary> monthlySummaries = 
                    dashboardQueryService.handle(new GetIncidentsByMonthQuery());
            
            List<MonthlyIncidentSummaryResource> resources = monthlySummaries.stream()
                    .map(MonthlyIncidentSummaryResourceFromEntityAssembler::toResourceFromEntity)
                    .collect(Collectors.toList());
            
            log.info("Successfully retrieved {} monthly incident summaries", resources.size());
            return ResponseEntity.ok(resources);
            
        } catch (Exception e) {
            log.error("Error retrieving monthly incident summaries", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Exception handler for TripAnalyticNotFoundException
     */
    @ExceptionHandler(TripAnalyticNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTripAnalyticNotFoundException(TripAnalyticNotFoundException ex) {
        log.warn("Trip analytic not found: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
                "TRIP_NOT_FOUND",
                ex.getMessage(),
                System.currentTimeMillis()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Exception handler for general exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
        log.error("Unexpected error in dashboard controller", ex);
        ErrorResponse error = new ErrorResponse(
                "INTERNAL_ERROR",
                "An unexpected error occurred while processing the request",
                System.currentTimeMillis()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Error response DTO
     */
    private record ErrorResponse(
            String code,
            String message,
            Long timestamp
    ) {}
}
