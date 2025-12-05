package Proyect.IoTParkers.dashboard.application.internal.queryservices;

import Proyect.IoTParkers.alerts.domain.model.aggregates.Alert;
import Proyect.IoTParkers.alerts.domain.model.entities.Incident;
import Proyect.IoTParkers.alerts.domain.model.valueobjects.AlertType;
import Proyect.IoTParkers.dashboard.domain.exceptions.DashboardDataAggregationException;
import Proyect.IoTParkers.dashboard.domain.exceptions.TripAnalyticNotFoundException;
import Proyect.IoTParkers.dashboard.domain.model.aggregates.AlertAnalytic;
import Proyect.IoTParkers.dashboard.domain.model.aggregates.TripAnalytic;
import Proyect.IoTParkers.dashboard.domain.model.entities.IncidentDetail;
import Proyect.IoTParkers.dashboard.domain.model.entities.MonthlyIncidentSummary;
import Proyect.IoTParkers.dashboard.domain.model.queries.*;
import Proyect.IoTParkers.dashboard.domain.model.valueobjects.AlertSeverity;
import Proyect.IoTParkers.dashboard.domain.model.valueobjects.LocationData;
import Proyect.IoTParkers.dashboard.domain.services.DashboardQueryService;
import Proyect.IoTParkers.dashboard.infrastructure.acl.DashboardAlertContextFacade;
import Proyect.IoTParkers.dashboard.infrastructure.acl.DashboardFleetContextFacade;
import Proyect.IoTParkers.dashboard.infrastructure.acl.DashboardMonitoringContextFacade;
import Proyect.IoTParkers.dashboard.infrastructure.acl.DashboardProfileContextFacade;
import Proyect.IoTParkers.dashboard.infrastructure.acl.DashboardTripContextFacade;
import Proyect.IoTParkers.monitoring.domain.model.aggregates.MonitoringSession;
import Proyect.IoTParkers.monitoring.domain.model.entities.TelemetryData;
import Proyect.IoTParkers.trip.domain.model.aggregates.Trip;
import Proyect.IoTParkers.trip.domain.model.entities.DeliveryOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Dashboard Query Service Implementation
 * Aggregates data from multiple bounded contexts to provide analytics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardQueryServiceImpl implements DashboardQueryService {

    private final DashboardTripContextFacade tripContextFacade;
    private final DashboardAlertContextFacade alertContextFacade;
    private final DashboardFleetContextFacade fleetContextFacade;
    private final DashboardProfileContextFacade profileContextFacade;
    private final DashboardMonitoringContextFacade monitoringContextFacade;

    @Override
    @Transactional(readOnly = true)
    public List<TripAnalytic> handle(GetAllTripsAnalyticsQuery query) {
        log.info("Handling GetAllTripsAnalyticsQuery");
        
        try {
            // Get all trips from Trip context
            List<Trip> trips = tripContextFacade.getAllTrips();
            log.debug("Found {} trips from Trip context", trips.size());
            
            // Build trip analytics from trips
            List<TripAnalytic> tripAnalytics = trips.stream()
                    .map(this::buildTripAnalytic)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            
            log.info("Successfully built {} trip analytics", tripAnalytics.size());
            return tripAnalytics;
            
        } catch (Exception e) {
            log.error("Error aggregating trip analytics data", e);
            throw new DashboardDataAggregationException(
                    "Failed to aggregate trip analytics data: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TripAnalytic> handle(GetTripAnalyticByIdQuery query) {
        log.info("Handling GetTripAnalyticByIdQuery for trip ID: {}", query.tripId());
        
        try {
            // Get trip from Trip context
            Optional<Trip> tripOpt = tripContextFacade.getTripById(query.tripId());
            
            if (tripOpt.isEmpty()) {
                log.warn("Trip not found for ID: {}", query.tripId());
                throw new TripAnalyticNotFoundException(query.tripId());
            }
            
            // Build trip analytic from trip
            Optional<TripAnalytic> tripAnalytic = buildTripAnalytic(tripOpt.get());
            
            if (tripAnalytic.isEmpty()) {
                log.warn("Failed to build TripAnalytic for trip ID: {}", query.tripId());
                throw new TripAnalyticNotFoundException(query.tripId());
            }
            
            log.info("Successfully built trip analytic for trip {}", query.tripId());
            return tripAnalytic;
            
        } catch (TripAnalyticNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error aggregating trip analytic data for trip {}", query.tripId(), e);
            throw new DashboardDataAggregationException(
                    "Failed to aggregate trip analytic data: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertAnalytic> handle(GetAllAlertsAnalyticsQuery query) {
        log.info("Handling GetAllAlertsAnalyticsQuery");
        
        try {
            // Get all alerts from Alert context
            List<Alert> alerts = alertContextFacade.getAllAlerts();
            log.debug("Found {} alerts from Alert context", alerts.size());
            
            // Build alert analytics from alerts
            List<AlertAnalytic> alertAnalytics = alerts.stream()
                    .map(this::buildAlertAnalytic)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            
            log.info("Successfully built {} alert analytics", alertAnalytics.size());
            return alertAnalytics;
            
        } catch (Exception e) {
            log.error("Error aggregating alert analytics data", e);
            throw new DashboardDataAggregationException(
                    "Failed to aggregate alert analytics data: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertAnalytic> handle(GetAlertsByTripIdQuery query) {
        log.info("Handling GetAlertsByTripIdQuery for trip ID: {}", query.tripId());
        
        try {
            // Get trip to access delivery orders
            Optional<Trip> tripOpt = tripContextFacade.getTripById(query.tripId());
            
            if (tripOpt.isEmpty()) {
                log.warn("Trip {} not found, returning empty alert list", query.tripId());
                return Collections.emptyList();
            }
            
            Trip trip = tripOpt.get();
            List<AlertAnalytic> alertAnalytics = new ArrayList<>();
            
            // For each delivery order, get associated alerts
            for (DeliveryOrder deliveryOrder : trip.getDeliveryOrderList()) {
                List<Alert> alerts = alertContextFacade.getAllAlerts().stream()
                        .filter(alert -> alert.getDeliveryOrderId() != null &&
                                alert.getDeliveryOrderId().deliveryOrderId().equals(deliveryOrder.getId()))
                        .collect(Collectors.toList());
                
                // Build alert analytics
                alerts.stream()
                        .map(this::buildAlertAnalytic)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .forEach(alertAnalytics::add);
            }
            
            log.info("Successfully built {} alert analytics for trip {}", alertAnalytics.size(), query.tripId());
            return alertAnalytics;
            
        } catch (Exception e) {
            log.error("Error aggregating alert analytics data for trip {}", query.tripId(), e);
            throw new DashboardDataAggregationException(
                    "Failed to aggregate alert analytics data for trip: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyIncidentSummary> handle(GetIncidentsByMonthQuery query) {
        log.info("Handling GetIncidentsByMonthQuery");
        
        try {
            // Get all alerts to aggregate incidents
            List<Alert> alerts = alertContextFacade.getAllAlerts();
            log.debug("Found {} alerts to aggregate incidents from", alerts.size());
            
            // Group alerts by year and month (we need Alert to access AlertType)
            Map<String, Map<Integer, List<Alert>>> alertsByYearAndMonth = new HashMap<>();
            
            for (Alert alert : alerts) {
                // Use the first incident's timestamp (or alert creation time)
                if (!alert.getIncidents().isEmpty()) {
                    Incident firstIncident = alert.getIncidents().get(0);
                    Instant timestamp = firstIncident.getCreatedAt() != null ?
                            firstIncident.getCreatedAt().atZone(ZoneOffset.UTC).toInstant() : Instant.now();
                    int year = timestamp.atZone(ZoneOffset.UTC).getYear();
                    String month = timestamp.atZone(ZoneOffset.UTC).getMonth()
                            .getDisplayName(TextStyle.FULL, Locale.of("es", "ES"));
                    
                    alertsByYearAndMonth
                            .computeIfAbsent(month, k -> new HashMap<>())
                            .computeIfAbsent(year, k -> new ArrayList<>())
                            .add(alert);
                }
            }
            
            // Build monthly summaries
            List<MonthlyIncidentSummary> monthlySummaries = new ArrayList<>();
            
            for (Map.Entry<String, Map<Integer, List<Alert>>> monthEntry : alertsByYearAndMonth.entrySet()) {
                String month = monthEntry.getKey();
                
                for (Map.Entry<Integer, List<Alert>> yearEntry : monthEntry.getValue().entrySet()) {
                    Integer year = yearEntry.getKey();
                    List<Alert> monthlyAlerts = yearEntry.getValue();
                    
                    // Count temperature and movement incidents based on AlertType
                    long temperatureIncidents = monthlyAlerts.stream()
                            .filter(alert -> alert.getAlertType() == AlertType.TEMPERATURE)
                            .mapToLong(alert -> alert.getIncidents().size())
                            .sum();
                    
                    long movementIncidents = monthlyAlerts.stream()
                            .filter(alert -> alert.getAlertType() == AlertType.VIBRATION || 
                                           alert.getAlertType() == AlertType.TILT)
                            .mapToLong(alert -> alert.getIncidents().size())
                            .sum();
                    
                    // Total incidents
                    int totalIncidents = monthlyAlerts.stream()
                            .mapToInt(alert -> alert.getIncidents().size())
                            .sum();
                    
                    // Create summary
                    MonthlyIncidentSummary summary = new MonthlyIncidentSummary(
                            month,
                            year,
                            (int) temperatureIncidents,
                            (int) movementIncidents,
                            totalIncidents
                    );
                    
                    // Add incident details
                    for (Alert alert : monthlyAlerts) {
                        for (Incident incident : alert.getIncidents()) {
                            // Get device and vehicle info from alert
                            String vehiclePlate = "Unknown";
                            String deviceId = "Unknown";
                            
                            // Convert LocalDateTime to Instant
                            Instant incidentTimestamp = incident.getCreatedAt() != null ?
                                    incident.getCreatedAt().atZone(ZoneOffset.UTC).toInstant() : Instant.now();
                            
                            // Use AlertType as the incident type
                            String incidentType = alert.getAlertType().name();
                            
                            IncidentDetail detail = new IncidentDetail(
                                    incidentTimestamp,
                                    vehiclePlate,
                                    deviceId,
                                    incidentType
                            );
                            
                            summary.addIncident(detail);
                        }
                    }
                    
                    monthlySummaries.add(summary);
                }
            }
            
            log.info("Successfully built {} monthly incident summaries", monthlySummaries.size());
            return monthlySummaries;
            
        } catch (Exception e) {
            log.error("Error aggregating monthly incident data", e);
            throw new DashboardDataAggregationException(
                    "Failed to aggregate monthly incident data: " + e.getMessage());
        }
    }
    
    // Helper methods
    
    private Optional<TripAnalytic> buildTripAnalytic(Trip trip) {
        try {
            log.debug("Building trip analytic for trip {}", trip.getId());
            
            // Get vehicle plate - handle null vehicleId
            String vehiclePlate = "Unknown";
            if (trip.getVehicleId() != null) {
                vehiclePlate = fleetContextFacade.getVehiclePlate(trip.getVehicleId())
                        .orElse("Unknown");
            }
            
            // Get driver name - handle null driverId
            String driverName = "Unknown Driver";
            if (trip.getDriverId() != null) {
                driverName = profileContextFacade.getDriverName(trip.getDriverId())
                        .orElse("Unknown Driver");
            }
            
            // Get origin and destination
            String origin = trip.getOriginPoint() != null && trip.getOriginPoint().getLocation() != null ? 
                    trip.getOriginPoint().getLocation().address() : "Unknown";
            String destination = "Unknown";
            if (!trip.getDeliveryOrderList().isEmpty()) {
                DeliveryOrder lastDelivery = trip.getDeliveryOrderList().get(trip.getDeliveryOrderList().size() - 1);
                destination = lastDelivery.getLocation() != null ? 
                        lastDelivery.getLocation().address() : "Unknown";
            }
            
            // Calculate distance (simplified - in production, you'd use GPS coordinates)
            Integer distance = calculateDistance(trip);
            
            // Determine cargo type (simplified)
            String cargoType = determineCargoType(trip);
            
            // Convert LocalDateTime to Instant
            Instant startDate = trip.getStartedAt() != null ? 
                    trip.getStartedAt().atZone(ZoneOffset.UTC).toInstant() : null;
            Instant endDate = trip.getCompletedAt() != null ? 
                    trip.getCompletedAt().atZone(ZoneOffset.UTC).toInstant() : null;
            
            // Build TripAnalytic
            TripAnalytic tripAnalytic = new TripAnalytic(
                    trip.getId(),
                    startDate,
                    endDate,
                    origin,
                    destination,
                    vehiclePlate,
                    driverName,
                    cargoType,
                    trip.getStatus().name(),
                    distance,
                    trip.getMerchantId(),
                    trip.getDriverId(),
                    trip.getDeviceId(),
                    trip.getVehicleId()
            );
            
            // Get alerts associated with this trip's delivery orders and add to trip analytic
            for (DeliveryOrder deliveryOrder : trip.getDeliveryOrderList()) {
                List<Alert> alerts = alertContextFacade.getAllAlerts().stream()
                        .filter(alert -> alert.getDeliveryOrderId() != null &&
                                alert.getDeliveryOrderId().deliveryOrderId().equals(deliveryOrder.getId()))
                        .collect(Collectors.toList());
                
                alerts.forEach(alert -> tripAnalytic.addAlertId(String.valueOf(alert.getId())));
            }
            
            log.debug("Successfully built trip analytic for trip {}", trip.getId());
            return Optional.of(tripAnalytic);
            
        } catch (Exception e) {
            log.error("Error building trip analytic for trip {}", trip.getId(), e);
            return Optional.empty();
        }
    }
    
    private Optional<AlertAnalytic> buildAlertAnalytic(Alert alert) {
        try {
            log.debug("Building alert analytic for alert {}", alert.getId());
            
            // Get trip ID via delivery order
            Long tripId = null;
            String vehiclePlate = "Unknown";
            
            if (alert.getDeliveryOrderId() != null) {
                Long deliveryOrderId = alert.getDeliveryOrderId().deliveryOrderId();
                
                // Find trip that contains this delivery order
                List<Trip> allTrips = tripContextFacade.getAllTrips();
                for (Trip trip : allTrips) {
                    boolean found = trip.getDeliveryOrderList().stream()
                            .anyMatch(dо -> dо.getId().equals(deliveryOrderId));
                    
                    if (found) {
                        tripId = trip.getId();
                        vehiclePlate = fleetContextFacade.getVehiclePlate(trip.getVehicleId())
                                .orElse("Unknown");
                        break;
                    }
                }
            }
            
            // Get device ID and location from monitoring session
            String deviceId = "Unknown";
            LocationData location = null;
            Map<String, String> sensorDataMap = new HashMap<>();
            
            if (tripId != null) {
                Optional<MonitoringSession> sessionOpt = monitoringContextFacade
                        .getMonitoringSessionByTripId(String.valueOf(tripId));
                
                if (sessionOpt.isPresent()) {
                    MonitoringSession session = sessionOpt.get();
                    deviceId = session.getDeviceId();
                    
                    // Get latest telemetry data
                    Optional<TelemetryData> telemetryOpt = monitoringContextFacade
                            .getLatestTelemetryDataBySessionId(session.getId());
                    
                    if (telemetryOpt.isPresent()) {
                        TelemetryData telemetry = telemetryOpt.get();
                        location = new LocationData(
                                telemetry.getLatitude() != null ? telemetry.getLatitude().doubleValue() : null,
                                telemetry.getLongitude() != null ? telemetry.getLongitude().doubleValue() : null,
                                "Unknown Address" // You could use a geocoding service here
                        );
                        
                        sensorDataMap.put("temperature", String.valueOf(telemetry.getTemperature()));
                        sensorDataMap.put("humidity", String.valueOf(telemetry.getHumidity()));
                        sensorDataMap.put("vibration", String.valueOf(telemetry.getVibration()));
                    }
                }
            }
            
            // Map alert severity
            AlertSeverity severity = mapAlertSeverity(alert);
            
            // Check if resolved
            boolean resolved = alert.getAlertStatus().name().equals("CLOSED");
            
            // Convert LocalDateTime to Instant
            Instant timestamp = alert.getCreatedAt().atZone(ZoneOffset.UTC).toInstant();
            
            // Extract dates from first incident (using createdAt as startDate)
            Instant startDate = null;
            Instant acknowledgedDate = null;
            Instant endDate = null;
            
            if (!alert.getIncidents().isEmpty()) {
                Incident firstIncident = alert.getIncidents().get(0);
                
                // Use incident's createdAt as startDate
                if (firstIncident.getCreatedAt() != null) {
                    startDate = firstIncident.getCreatedAt().atZone(ZoneOffset.UTC).toInstant();
                }
                
                // Get acknowledgedAt if available
                if (firstIncident.getAcknowledgedAt() != null) {
                    acknowledgedDate = firstIncident.getAcknowledgedAt().atZone(ZoneOffset.UTC).toInstant();
                }
                
                // Get closedAt as endDate if available
                if (firstIncident.getClosedAt() != null) {
                    endDate = firstIncident.getClosedAt().atZone(ZoneOffset.UTC).toInstant();
                }
            }
            
            // Build AlertAnalytic
            AlertAnalytic alertAnalytic = new AlertAnalytic(
                    alert.getId(),
                    tripId,
                    deviceId,
                    vehiclePlate,
                    alert.getAlertType().name(),
                    severity,
                    timestamp,
                    location,
                    resolved,
                    alert.getDeliveryOrderId() != null ? 
                            alert.getDeliveryOrderId().deliveryOrderId() : null,
                    startDate,
                    acknowledgedDate,
                    endDate
            );
            
            // Set sensor data separately
            if (!sensorDataMap.isEmpty()) {
                alertAnalytic.setSensorData(sensorDataMap, timestamp);
            }
            
            log.debug("Successfully built alert analytic for alert {}", alert.getId());
            return Optional.of(alertAnalytic);
            
        } catch (Exception e) {
            log.error("Error building alert analytic for alert {}", alert.getId(), e);
            return Optional.empty();
        }
    }
    
    private Integer calculateDistance(Trip trip) {
        return (int) (Math.random() * 500); 
    }
    
    private String determineCargoType(Trip trip) {
        // Simplified cargo type determination
        // In production, you'd get this from delivery orders or trip metadata
        List<String> cargoTypes = Arrays.asList("Perecederos", "Electrónicos", "Textiles", "General");
        return cargoTypes.get((int) (Math.random() * cargoTypes.size()));
    }
    
    private AlertSeverity mapAlertSeverity(Alert alert) {
        // Map alert status/type to severity
        switch (alert.getAlertStatus()) {
            case OPEN:
                return alert.getAlertType() == AlertType.TEMPERATURE ||
                       alert.getAlertType() == AlertType.HUMIDITY ?
                       AlertSeverity.CRITICAL : AlertSeverity.HIGH;
            case ACKNOWLEDGED:
                return AlertSeverity.MEDIUM;
            case CLOSED:
                return AlertSeverity.LOW;
            default:
                return AlertSeverity.MEDIUM;
        }
    }
}
