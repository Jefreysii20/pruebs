package Proyect.IoTParkers.iam.interfaces.rest.transform;

import Proyect.IoTParkers.iam.domain.model.commands.SignUpCommand;
import Proyect.IoTParkers.iam.domain.model.entities.Role;
import Proyect.IoTParkers.iam.interfaces.rest.resources.SignUpResource;

import java.util.List;

public class SignUpCommandFromResourceAssembler {

    public static SignUpCommand toCommandFromResource(SignUpResource resource) {

        List<Role> roles = (resource.roles() != null && !resource.roles().isEmpty())
                ? resource.roles().stream()
                .map(Role::toRoleFromName)
                .toList()
                : List.of(Role.getDefaultRole());

        return new SignUpCommand(
                resource.email(),
                resource.password(),
                roles
        );
    }
}
