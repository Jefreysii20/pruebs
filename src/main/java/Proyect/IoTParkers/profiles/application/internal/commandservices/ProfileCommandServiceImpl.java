package Proyect.IoTParkers.profiles.application.internal.commandservices;

import Proyect.IoTParkers.profiles.domain.exceptions.ProfileNotFoundException;
import Proyect.IoTParkers.profiles.domain.model.aggregates.Profile;
import Proyect.IoTParkers.profiles.domain.model.commands.CreatePartialProfileCommand;
import Proyect.IoTParkers.profiles.domain.model.commands.CreateProfileCommand;
import Proyect.IoTParkers.profiles.domain.model.commands.UpdateProfileCommand;
import Proyect.IoTParkers.profiles.domain.services.ProfileCommandService;
import Proyect.IoTParkers.profiles.infrastructure.persistence.jpa.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProfileCommandServiceImpl implements ProfileCommandService {
    @Autowired
    private ProfileRepository profileRepository;

    @Override
    public Profile handle(CreateProfileCommand command) {
        var profile = new Profile(command);
        return profileRepository.save(profile);
    }

    @Override
    public Profile handle(UpdateProfileCommand command) {
        var maybeProfile = profileRepository.findById(command.id());

        if (maybeProfile.isEmpty()) {
            throw new ProfileNotFoundException("Profile with id " + command.id() + " not found");
        }

        var profile = maybeProfile.get();
        profile.updateFrom(command.firstName(),
                command.lastName(),
                command.birthDate(),
                command.phoneNumber(),
                command.documentType(),
                command.document());

        return profileRepository.save(profile);
    }

    @Override
    public Profile handle(CreatePartialProfileCommand command) {
        var profile = new Profile();
        profile.setFirstName(command.firstName());
        profile.setLastName(command.lastName());
        profile.setUserId(command.userId());
        return profileRepository.save(profile);
    }
}
