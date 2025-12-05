package Proyect.IoTParkers.iam.interfaces.rest;

import Proyect.IoTParkers.iam.application.internal.commandservices.TokenRevocationCommandService;
import Proyect.IoTParkers.iam.application.internal.outboundservices.acl.ExternalProfileService;
import Proyect.IoTParkers.iam.domain.model.commands.*;
import Proyect.IoTParkers.iam.domain.model.queries.GetUserByEmailQuery;
import Proyect.IoTParkers.iam.domain.model.queries.UserQueryService;
import Proyect.IoTParkers.iam.domain.model.valueobjects.TokenPair;
import Proyect.IoTParkers.iam.domain.services.SessionCommandService;
import Proyect.IoTParkers.iam.domain.services.UserCommandService;
import Proyect.IoTParkers.iam.infrastructure.tokens.jwt.BearerTokenService;
import Proyect.IoTParkers.iam.interfaces.rest.resources.*;
import Proyect.IoTParkers.iam.interfaces.rest.transform.AuthenticatedUserResourceFromEntityAssembler;
import Proyect.IoTParkers.iam.interfaces.rest.transform.SignInCommandFromResourceAssembler;
import Proyect.IoTParkers.iam.interfaces.rest.transform.SignUpCommandFromResourceAssembler;
import Proyect.IoTParkers.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v1/authentication", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Authentication Endpoints")
public class AuthenticationController {

    private final UserCommandService userCommandService;
    private final BearerTokenService tokenService;
    private final TokenRevocationCommandService tokenRevocationCommandService;
    private final UserQueryService userQueryService;
    private final ExternalProfileService externalProfileService;
    private final SessionCommandService sessionCommandService;

    public AuthenticationController(UserCommandService userCommandService,
                                    BearerTokenService tokenService,
                                    TokenRevocationCommandService tokenRevocationCommandService,
                                    UserQueryService userQueryService,
                                    ExternalProfileService externalProfileService,
                                    SessionCommandService sessionCommandService) {
        this.userCommandService = userCommandService;
        this.tokenService = tokenService;
        this.tokenRevocationCommandService = tokenRevocationCommandService;
        this.userQueryService = userQueryService;
        this.externalProfileService = externalProfileService;
        this.sessionCommandService = sessionCommandService;
    }

    // ---------------------------------------------------------
    // POST /sign-in
    // ---------------------------------------------------------
    @Operation(
            summary = "Sign in",
            description = "Authenticates a user with email and password and returns a JWT access/refresh token pair."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successful authentication."),
            @ApiResponse(responseCode = "401", description = "Invalid credentials.")
    })
    @PostMapping("/sign-in")
    public ResponseEntity<TokenPairResource> signIn(@RequestBody @Valid SignInResource signInResource) {

        var cmd = SignInCommandFromResourceAssembler.toCommandFromResource(signInResource);
        var result = userCommandService.handle(cmd);
        if (result.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        var user = result.get();

        // === Generate ACCESS token ===
        String accessToken = tokenService.generateToken(
                user.getEmail(),
                user.getId(),
                user.getSerializedRoles()
        );

        // === Generate REFRESH token ===
        String refreshToken = tokenService.allocateRefreshToken(user.getEmail());

        // Register refresh token (CQRS)
        sessionCommandService.handle(new RegisterRefreshTokenCommand(user.getId(), refreshToken));

        var resource = new TokenPairResource(accessToken, refreshToken);
        return ResponseEntity.ok(resource);
    }

    // ---------------------------------------------------------
    // POST /sign-up
    // ---------------------------------------------------------
    @Operation(
            summary = "Sign up",
            description = "Registers a new user with email, password and roles, and creates a partial profile in the Profiles bounded context."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User successfully registered."),
            @ApiResponse(responseCode = "400", description = "Invalid data or registration error."),
            @ApiResponse(responseCode = "409", description = "Email is already in use.")
    })
    @PostMapping("/sign-up")
    public ResponseEntity<UserResource> signUp(@RequestBody @Valid SignUpResource signUpResource) {
        var signUpCommand = SignUpCommandFromResourceAssembler.toCommandFromResource(signUpResource);
        var user = userCommandService.handle(signUpCommand);
        if (user.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        // Create partial profile in Profiles BC via ACL
        externalProfileService.createPartialProfile(
                user.get().getId(),
                signUpResource.profile().firstName(),
                signUpResource.profile().lastName()
        );

        var userResource = UserResourceFromEntityAssembler.toResourceFromEntity(user.get());
        return new ResponseEntity<>(userResource, HttpStatus.CREATED);
    }

    // ---------------------------------------------------------
    // POST /verify-token
    // ---------------------------------------------------------
    @Operation(
            summary = "Verify token",
            description = "Verifies the access token sent in the Authorization header and returns the authenticated user information."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Valid token."),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token.")
    })
    @PostMapping("/verify-token")
    public ResponseEntity<AuthenticatedUserResource> verifyToken(HttpServletRequest request) {
        String token = tokenService.getBearerTokenFrom(request);
        if (token == null || !tokenService.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = tokenService.getUsernameFromToken(token);
        var userOpt = userQueryService.handle(new GetUserByEmailQuery(email));
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var user = userOpt.get();
        var resource = AuthenticatedUserResourceFromEntityAssembler.toResourceFromEntity(user, token);
        return ResponseEntity.ok(resource);
    }

    // ---------------------------------------------------------
    // POST /refresh (CQRS)
    // ---------------------------------------------------------
    @Operation(
            summary = "Refresh token",
            description = "Validates the provided refresh token and issues a new access/refresh token pair."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token successfully refreshed."),
            @ApiResponse(responseCode = "401", description = "Missing, invalid or expired refresh token.")
    })
    @PostMapping("/refresh")
    public ResponseEntity<TokenPairResource> refresh(@RequestBody RefreshTokenResource body) {

        String refreshToken = body.refreshToken();
        if (refreshToken == null || refreshToken.isBlank())
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        // CQRS command for refresh
        TokenPair pair = sessionCommandService.handle(new RefreshAccessTokenCommand(refreshToken));

        return ResponseEntity.ok(new TokenPairResource(pair.accessToken(), pair.refreshToken()));
    }

    // ---------------------------------------------------------
    // POST /logout (single device)
    // ---------------------------------------------------------
    @Operation(
            summary = "Logout from current device",
            description = "Revokes the provided refresh token so it can no longer be used."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Logout successful. Token revoked."),
            @ApiResponse(responseCode = "401", description = "Invalid or missing refresh token.")
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody RefreshTokenResource body) {
        String refresh = body.refreshToken();
        if (refresh == null || refresh.isBlank()) return ResponseEntity.badRequest().build();

        tokenRevocationCommandService.handle(new RevokeTokenCommand(refresh));
        return ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------
    // POST /logout-all (all devices)
    // ---------------------------------------------------------
    @Operation(
            summary = "Logout from all devices",
            description = "Revokes all refresh tokens for the authenticated user, logging out from all devices."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Logout from all devices successful."),
            @ApiResponse(responseCode = "401", description = "Missing or invalid access token.")
    })
    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAllDevices(HttpServletRequest request) {
        String accessToken = tokenService.getBearerTokenFrom(request);
        if (accessToken == null || !tokenService.validateToken(accessToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // We only accept ACCESS tokens here
        if (tokenService.isRefreshToken(accessToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = tokenService.getUsernameFromToken(accessToken);
        var userOpt = userQueryService.handle(new GetUserByEmailQuery(email));
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Long userId = userOpt.get().getId();

        // CQRS command
        sessionCommandService.handle(new LogoutAllDevicesCommand(userId));

        return ResponseEntity.noContent().build();
    }
}
