package Proyect.IoTParkers.profiles.application.internal.queryservices;

import Proyect.IoTParkers.profiles.domain.exceptions.ProfileNotFoundException;
import Proyect.IoTParkers.profiles.domain.model.aggregates.Profile;
import Proyect.IoTParkers.profiles.domain.model.queries.GetAllProfilesQuery;
import Proyect.IoTParkers.profiles.domain.model.queries.GetProfileByIdQuery;
import Proyect.IoTParkers.profiles.domain.model.queries.GetProfileByUserIdQuery;
import Proyect.IoTParkers.profiles.domain.services.ProfileQueryService;
import Proyect.IoTParkers.profiles.infrastructure.persistence.jpa.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfileQueryServiceImpl implements ProfileQueryService {
    @Autowired
    private ProfileRepository profileRepository;

    @Override
    public Profile handle(GetProfileByIdQuery query) {
        var maybeProfile = profileRepository.findById(query.id());

        if (maybeProfile.isEmpty()) {
            throw new ProfileNotFoundException("Profile with id " + query.id() + " not found");
        }


        return maybeProfile.get();
    }

    @Override
    public Profile handle(GetProfileByUserIdQuery query) {
        var maybeProfile = profileRepository.findByUserId(query.userId());

        if (maybeProfile.isEmpty()) {
            throw new ProfileNotFoundException("Profile with userId " + query.userId() + " not found");
        }


        return maybeProfile.get();
    }

    @Override
    public List<Profile> handle(GetAllProfilesQuery query) {
        var profiles = profileRepository.findAll();
        return profiles;
    }
}
