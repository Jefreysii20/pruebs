package Proyect.IoTParkers.profiles.interfaces.rest.resources;

import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CreateProfileResource(String firstName, String lastName, LocalDate birthDate, String phoneNumber,
                                    @Pattern(regexp = "DNI|CEX|PASSPORT", message = "documentType must be one of: DNI, CEX, PASSPORT") String documentType,
                                    String document,
                                    Long userId) {
}