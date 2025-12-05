package Proyect.IoTParkers.iam.domain.model.exceptions;

public class EmailAlreadyInUseException extends RuntimeException {
    public EmailAlreadyInUseException(String email) {
        super("Email '%s' is already registered".formatted(email));
    }
}
