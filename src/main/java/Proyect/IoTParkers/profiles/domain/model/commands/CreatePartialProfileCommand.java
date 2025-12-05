package Proyect.IoTParkers.profiles.domain.model.commands;

public record CreatePartialProfileCommand(
        String firstName,
        String lastName,
        Long userId
) {

}
