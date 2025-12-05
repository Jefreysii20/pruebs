package Proyect.IoTParkers.dashboard.infrastructure.acl;

import Proyect.IoTParkers.alerts.domain.model.aggregates.Alert;
import Proyect.IoTParkers.alerts.infrastructure.persistence.jpa.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Anti-Corruption Layer Facade for Alert bounded context
 * Provides controlled access to Alert data for Dashboard analytics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardAlertContextFacade {
    
    private final AlertRepository alertRepository;
    
    /**
     * Get all alerts
     */
    public List<Alert> getAllAlerts() {
        log.debug("ACL: Fetching all alerts from Alert context");
        return alertRepository.findAll();
    }
    
    /**
     * Get alert by ID
     */
    public Optional<Alert> getAlertById(Long alertId) {
        log.debug("ACL: Fetching alert {} from Alert context", alertId);
        return alertRepository.findById(alertId);
    }
    
    /**
     * Check if alert exists by ID
     */
    public boolean alertExists(Long alertId) {
        log.debug("ACL: Checking if alert {} exists in Alert context", alertId);
        return alertRepository.existsById(alertId);
    }
}
