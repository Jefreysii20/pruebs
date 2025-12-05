package Proyect.IoTParkers.iam.application.internal.commandservices;

import Proyect.IoTParkers.iam.domain.model.aggregates.User;
import Proyect.IoTParkers.iam.domain.model.commands.LogoutAllDevicesCommand;
import Proyect.IoTParkers.iam.domain.model.commands.RefreshAccessTokenCommand;
import Proyect.IoTParkers.iam.domain.model.commands.RegisterRefreshTokenCommand;
import Proyect.IoTParkers.iam.domain.model.entities.RevokedToken;
import Proyect.IoTParkers.iam.domain.model.entities.UserRefreshToken;
import Proyect.IoTParkers.iam.domain.model.exceptions.InvalidCredentialsException;
import Proyect.IoTParkers.iam.domain.model.queries.GetUserByEmailQuery;
import Proyect.IoTParkers.iam.domain.model.queries.UserQueryService;
import Proyect.IoTParkers.iam.domain.model.valueobjects.TokenPair;
import Proyect.IoTParkers.iam.domain.services.SessionCommandService;
import Proyect.IoTParkers.iam.infrastructure.persistence.jpa.repositories.RevokedTokenRepository;
import Proyect.IoTParkers.iam.infrastructure.persistence.jpa.repositories.UserRefreshTokenRepository;
import Proyect.IoTParkers.iam.infrastructure.tokens.jwt.BearerTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class SessionCommandServiceImpl implements SessionCommandService {

    private final BearerTokenService tokenService;
    private final UserQueryService userQueryService;
    private final UserRefreshTokenRepository userRefreshTokenRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final TokenRevocationCommandService tokenRevocationCommandService;

    public SessionCommandServiceImpl(BearerTokenService tokenService,
                                     UserQueryService userQueryService,
                                     UserRefreshTokenRepository userRefreshTokenRepository,
                                     RevokedTokenRepository revokedTokenRepository,
                                     TokenRevocationCommandService tokenRevocationCommandService) {
        this.tokenService = tokenService;
        this.userQueryService = userQueryService;
        this.userRefreshTokenRepository = userRefreshTokenRepository;
        this.revokedTokenRepository = revokedTokenRepository;
        this.tokenRevocationCommandService = tokenRevocationCommandService;
    }

    // -------------------------
    // RegisterRefreshTokenCommand
    // -------------------------
    @Override
    public void handle(RegisterRefreshTokenCommand command) {
        String refreshToken = command.refreshToken();
        if (refreshToken == null || refreshToken.isBlank()) return;

        String jti = tokenService.getJti(refreshToken);
        if (jti == null || jti.isBlank()) return;

        String jtiHash = sha256Hex(jti);

        // Avoid duplicates
        if (userRefreshTokenRepository.findByJtiHash(jtiHash).isPresent()) return;

        Instant expiresAt = tokenService.getExpiration(refreshToken).toInstant();

        var entity = new UserRefreshToken(
                null,
                command.userId(),
                jtiHash,
                expiresAt,
                false
        );

        userRefreshTokenRepository.save(entity);
    }

    // -------------------------
    // RefreshAccessTokenCommand
    // -------------------------
    @Override
    public TokenPair handle(RefreshAccessTokenCommand command) {
        String refreshToken = command.refreshToken();
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidCredentialsException();
        }

        // 1) Basic validation (signature, expiration)
        if (!tokenService.validateToken(refreshToken)) {
            throw new InvalidCredentialsException();
        }

        // 2) Must be REFRESH token
        if (!tokenService.isRefreshToken(refreshToken)) {
            throw new InvalidCredentialsException();
        }

        // 3) Look up stored refresh token by jti_hash
        String jti = tokenService.getJti(refreshToken);
        String jtiHash = sha256Hex(jti);

        var storedOpt = userRefreshTokenRepository.findByJtiHash(jtiHash);
        if (storedOpt.isEmpty()) {
            throw new InvalidCredentialsException();
        }

        UserRefreshToken stored = storedOpt.get();

        // 4) Check not revoked and not expired
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidCredentialsException();
        }

        // 5) Load user from email in token
        String email = tokenService.getUsernameFromToken(refreshToken);
        User user = userQueryService.handle(new GetUserByEmailQuery(email))
                .orElseThrow(InvalidCredentialsException::new);

        // 6) Issue new access + refresh
        String newAccess = tokenService.generateToken(
                user.getEmail(),
                user.getId(),
                user.getSerializedRoles()
        );

        String newRefresh = tokenService.allocateRefreshToken(user.getEmail());

        // 7) Revoke old refresh
        stored.setRevoked(true);
        userRefreshTokenRepository.save(stored);

        // Also add to revoked_tokens table
        tokenRevocationCommandService.handle(
                new Proyect.IoTParkers.iam.domain.model.commands.RevokeTokenCommand(refreshToken)
        );

        // 8) Register new refresh token
        handle(new RegisterRefreshTokenCommand(user.getId(), newRefresh));

        return new TokenPair(newAccess, newRefresh);
    }

    // -------------------------
    // LogoutAllDevicesCommand
    // -------------------------
    @Override
    public void handle(LogoutAllDevicesCommand command) {
        Long userId = command.userId();
        Instant now = Instant.now();

        List<UserRefreshToken> activeTokens =
                userRefreshTokenRepository.findAllByUserIdAndRevokedFalseAndExpiresAtAfter(userId, now);

        if (activeTokens.isEmpty()) return;

        for (UserRefreshToken t : activeTokens) {
            t.setRevoked(true);

            // Store in revoked_tokens table if not already present
            if (!revokedTokenRepository.existsByJtiHash(t.getJtiHash())) {
                revokedTokenRepository.save(new RevokedToken(t.getJtiHash(), t.getExpiresAt()));
            }
        }

        userRefreshTokenRepository.saveAll(activeTokens);
    }

    // -------------------------
    // helpers
    // -------------------------
    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not supported", e);
        }
    }
}
