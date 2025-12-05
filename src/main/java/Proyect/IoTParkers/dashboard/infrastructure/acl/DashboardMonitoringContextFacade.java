package Proyect.IoTParkers.dashboard.infrastructure.acl;

import Proyect.IoTParkers.monitoring.domain.model.aggregates.MonitoringSession;
import Proyect.IoTParkers.monitoring.domain.model.entities.TelemetryData;
import Proyect.IoTParkers.monitoring.infrastructure.persistence.jpa.IMonitoringSessionRepository;
import Proyect.IoTParkers.monitoring.infrastructure.persistence.jpa.ITelemetryDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Anti-Corruption Layer Facade for Monitoring bounded context
 * Provides controlled access to Monitoring and Telemetry data for Dashboard analytics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardMonitoringContextFacade {
    
    private final IMonitoringSessionRepository monitoringSessionRepository;
    private final ITelemetryDataRepository telemetryDataRepository;
    
    /**
     * Get monitoring session by trip ID
     */
    public Optional<MonitoringSession> getMonitoringSessionByTripId(String tripId) {
        log.debug("ACL: Fetching monitoring session for trip {} from Monitoring context", tripId);
        return monitoringSessionRepository.findByTripId(tripId);
    }
    
    /**
     * Get telemetry data by session
     */
    public List<TelemetryData> getTelemetryDataBySession(MonitoringSession session) {
        log.debug("ACL: Fetching telemetry data for session {} from Monitoring context", session.getId());
        return session.getTelemetry();
    }
    
    /**
     * Get latest telemetry data for session
     */
    public Optional<TelemetryData> getLatestTelemetryDataBySessionId(Long sessionId) {
        log.debug("ACL: Fetching latest telemetry for session {} from Monitoring context", sessionId);
        List<TelemetryData> telemetryList = telemetryDataRepository.findAllBySessionId(sessionId);
        return telemetryList.isEmpty() ? Optional.empty() : Optional.of(telemetryList.get(0));
    }
}
