package Proyect.IoTParkers.iam.domain.model.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String email) {
        super("User with email '%s' not found".formatted(email));
    }
}
