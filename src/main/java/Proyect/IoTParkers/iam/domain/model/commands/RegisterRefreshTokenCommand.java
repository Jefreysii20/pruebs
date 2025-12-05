package Proyect.IoTParkers.iam.domain.model.commands;

public record RegisterRefreshTokenCommand(Long userId, String refreshToken) { }
