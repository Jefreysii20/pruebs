package Proyect.IoTParkers.iam.domain.model.exceptions;

import Proyect.IoTParkers.iam.domain.model.valueobjects.Roles;

public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException(Roles role) {
        super("Role '%s' not found".formatted(role.name()));
    }
}
