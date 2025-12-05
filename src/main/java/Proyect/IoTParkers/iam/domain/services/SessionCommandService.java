package Proyect.IoTParkers.iam.domain.services;

import Proyect.IoTParkers.iam.domain.model.commands.LogoutAllDevicesCommand;
import Proyect.IoTParkers.iam.domain.model.commands.RefreshAccessTokenCommand;
import Proyect.IoTParkers.iam.domain.model.commands.RegisterRefreshTokenCommand;
import Proyect.IoTParkers.iam.domain.model.valueobjects.TokenPair;

public interface SessionCommandService {

    /**
     * Register a newly issued refresh token for a given user.
     */
    void handle(RegisterRefreshTokenCommand command);

    /**
     * Refresh the tokens using a valid refresh token.
     * Returns a new access/refresh token pair.
     */
    TokenPair handle(RefreshAccessTokenCommand command);

    /**
     * Logout from all devices by revoking all refresh tokens of the user.
     */
    void handle(LogoutAllDevicesCommand command);
}
