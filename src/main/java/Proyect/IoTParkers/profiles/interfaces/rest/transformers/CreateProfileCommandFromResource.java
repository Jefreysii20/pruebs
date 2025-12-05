package Proyect.IoTParkers.profiles.interfaces.rest.transformers;

import Proyect.IoTParkers.profiles.domain.model.commands.CreateProfileCommand;
import Proyect.IoTParkers.profiles.interfaces.rest.resources.CreateProfileResource;
import org.springframework.stereotype.Component;

@Component
public final class CreateProfileCommandFromResource {
    public static CreateProfileCommand toCommandFromResource(CreateProfileResource resource) {
        return new CreateProfileCommand(
                resource.firstName(),
                resource.lastName(),
                resource.birthDate(),
                resource.phoneNumber(),
                resource.documentType(),
                resource.document(),
                resource.userId()
        );
    }
}
