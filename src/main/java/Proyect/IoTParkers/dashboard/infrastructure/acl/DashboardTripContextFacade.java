package Proyect.IoTParkers.dashboard.infrastructure.acl;

import Proyect.IoTParkers.trip.domain.model.aggregates.Trip;
import Proyect.IoTParkers.trip.infrastructure.persistence.jpa.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Anti-Corruption Layer Facade for Trip bounded context
 * Provides controlled access to Trip data for Dashboard analytics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardTripContextFacade {
    
    private final TripRepository tripRepository;
    
    /**
     * Get all trips
     */
    public List<Trip> getAllTrips() {
        log.debug("ACL: Fetching all trips from Trip context");
        return tripRepository.findAll();
    }
    
    /**
     * Get trip by ID
     */
    public Optional<Trip> getTripById(Long tripId) {
        log.debug("ACL: Fetching trip {} from Trip context", tripId);
        return tripRepository.findById(tripId);
    }
    
    /**
     * Check if trip exists by ID
     */
    public boolean tripExists(Long tripId) {
        log.debug("ACL: Checking if trip {} exists in Trip context", tripId);
        return tripRepository.existsById(tripId);
    }
}
