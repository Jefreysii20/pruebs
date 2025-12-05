package Proyect.IoTParkers.dashboard.infrastructure.acl;

import Proyect.IoTParkers.profiles.domain.model.aggregates.Profile;
import Proyect.IoTParkers.profiles.infrastructure.persistence.jpa.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Anti-Corruption Layer Facade for Profile bounded context
 * Provides controlled access to Profile data for Dashboard analytics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardProfileContextFacade {
    
    private final ProfileRepository profileRepository;
    
    /**
     * Get profile by user ID
     */
    public Optional<Profile> getProfileByUserId(Long userId) {
        log.debug("ACL: Fetching profile for user {} from Profile context", userId);
        return profileRepository.findByUserId(userId);
    }
    
    /**
     * Get driver full name by user ID
     */
    public Optional<String> getDriverName(Long userId) {
        if (userId == null) {
            log.warn("ACL: Cannot fetch driver name - userId is null");
            return Optional.empty();
        }
        log.debug("ACL: Fetching driver name for user {} from Profile context", userId);
        return profileRepository.findByUserId(userId)
                .map(profile -> profile.getFirstName() + " " + profile.getLastName());
    }
}
