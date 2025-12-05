package Proyect.IoTParkers.profiles.domain.services;

import Proyect.IoTParkers.profiles.domain.model.aggregates.Profile;
import Proyect.IoTParkers.profiles.domain.model.commands.CreatePartialProfileCommand;
import Proyect.IoTParkers.profiles.domain.model.commands.CreateProfileCommand;
import Proyect.IoTParkers.profiles.domain.model.commands.UpdateProfileCommand;

public interface ProfileCommandService {
    Profile handle(CreateProfileCommand command);

    Profile handle(UpdateProfileCommand command);

    Profile handle(CreatePartialProfileCommand command);
}
