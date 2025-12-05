package Proyect.IoTParkers.profiles.interfaces.rest.transformers;


import Proyect.IoTParkers.profiles.domain.model.commands.UpdateProfileCommand;
import Proyect.IoTParkers.profiles.domain.model.valueobjects.DocumentType;
import Proyect.IoTParkers.profiles.interfaces.rest.resources.UpdateProfileResource;

public final class UpdateProfileCommandFromResourceAssembler {

    public static UpdateProfileCommand toCommandFromResource(Long id, UpdateProfileResource resource) {
        return new UpdateProfileCommand(
                id,
                resource.firstName(),
                resource.lastName(),
                resource.birthDate(),
                resource.phoneNumber(),
                DocumentType.valueOf(resource.documentType()),
                resource.document()
        );
    }
}
