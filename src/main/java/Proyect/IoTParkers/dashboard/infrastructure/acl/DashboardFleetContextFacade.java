package Proyect.IoTParkers.dashboard.infrastructure.acl;

import Proyect.IoTParkers.fleet.domain.model.aggregates.Vehicle;
import Proyect.IoTParkers.fleet.infrastructure.persistence.jpa.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Anti-Corruption Layer Facade for Fleet bounded context
 * Provides controlled access to Vehicle data for Dashboard analytics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardFleetContextFacade {
    
    private final VehicleRepository vehicleRepository;
    
    /**
     * Get vehicle by ID
     */
    public Optional<Vehicle> getVehicleById(Long vehicleId) {
        log.debug("ACL: Fetching vehicle {} from Fleet context", vehicleId);
        return vehicleRepository.findById(vehicleId);
    }
    
    /**
     * Get vehicle plate by vehicle ID
     */
    public Optional<String> getVehiclePlate(Long vehicleId) {
        if (vehicleId == null) {
            log.warn("ACL: Cannot fetch vehicle plate - vehicleId is null");
            return Optional.empty();
        }
        log.debug("ACL: Fetching vehicle plate for vehicle {} from Fleet context", vehicleId);
        return vehicleRepository.findById(vehicleId)
                .map(vehicle -> vehicle.getPlate().value());
    }
}
