package Proyect.IoTParkers.profiles.interfaces.acl;

import Proyect.IoTParkers.profiles.domain.model.commands.CreatePartialProfileCommand;
import Proyect.IoTParkers.profiles.domain.services.ProfileCommandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProfileContextFacade {

    @Autowired
    private ProfileCommandService profileCommandService;

    public Long createPartialProfile(Long userId, String firstName, String lastName) {
        var command = new CreatePartialProfileCommand(firstName, lastName, userId);

        var profile = profileCommandService.handle(command);

        return profile.getId();
    }
}
