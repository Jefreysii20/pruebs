package Proyect.IoTParkers.profiles.interfaces.rest.transformers;

import Proyect.IoTParkers.profiles.domain.model.aggregates.Profile;
import Proyect.IoTParkers.profiles.interfaces.rest.resources.ProfileResource;
import org.springframework.stereotype.Component;

@Component
public final class ProfileResourceFromEntityAssembler {

    public static ProfileResource toResourceFromEntity(Profile entity) {
        return new ProfileResource(
                entity.getId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getPhoneNumber(),
                entity.getBirthDate(),
                entity.getDocumentType() == null ? null : entity.getDocumentType().toString(),
                entity.getDocument(),
                entity.getUserId()
        );
    }
}
