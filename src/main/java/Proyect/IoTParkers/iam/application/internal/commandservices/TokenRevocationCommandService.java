package Proyect.IoTParkers.iam.application.internal.commandservices;

import Proyect.IoTParkers.iam.domain.model.commands.RevokeTokenCommand;
import Proyect.IoTParkers.iam.domain.model.entities.RevokedToken;
import Proyect.IoTParkers.iam.infrastructure.persistence.jpa.repositories.RevokedTokenRepository;
import Proyect.IoTParkers.iam.infrastructure.tokens.jwt.BearerTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

@Service
@Transactional
public class TokenRevocationCommandService {

    private final RevokedTokenRepository revokedTokenRepository;
    private final BearerTokenService tokenService;

    public TokenRevocationCommandService(RevokedTokenRepository revokedTokenRepository,
                                         BearerTokenService tokenService) {
        this.revokedTokenRepository = revokedTokenRepository;
        this.tokenService = tokenService;
    }

    public void handle(RevokeTokenCommand command) {
        String token = command.token();
        if (token == null || token.isBlank()) return;

        String jti = tokenService.getJti(token);
        if (jti == null || jti.isBlank()) return;

        String jtiHash = sha256Hex(jti);
        if (revokedTokenRepository.existsByJtiHash(jtiHash)) return;

        Instant expiresAt = tokenService.getExpiration(token).toInstant();
        revokedTokenRepository.save(new RevokedToken(jtiHash, expiresAt));
    }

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
