package Proyect.IoTParkers.iam.infrastructure.tokens.jwt;

import Proyect.IoTParkers.iam.application.internal.outboundservices.tokens.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;

import java.util.Date;
import java.util.Map;

/**
 * Servicio de tokens Bearer/JWT sobre TokenService.
 */
public interface BearerTokenService extends TokenService {

    /** Extrae el Bearer token del header Authorization (o null si no está). */
    String getBearerTokenFrom(HttpServletRequest request);

    /** Emite un JWT para el principal autenticado. */
    String allocateToken(Authentication authentication);

    /** Emite un JWT para el subject (username/userId). */
    String allocateToken(String subject);

    /** Obtiene el subject (username/userId) desde el JWT. */
    String getUsernameFromToken(String token);

    /** Valida firma/formato/expiración del JWT. */
    boolean validateToken(String token);

    /** Emite ACCESS token con claims extra opcionales. */
    String allocateAccessToken(String userId, Map<String, Object> extraClaims);

    /** Emite REFRESH token (typ=refresh) para userId. */
    String allocateRefreshToken(String userId);

    /** Indica si el token es de tipo REFRESH. */
    boolean isRefreshToken(String token);

    /** Obtiene el JTI (ID único del token). */
    String getJti(String token);

    /** Fecha de expiración del token. */
    Date getExpiration(String token);

    // -------------------------------------------------
    // Helper por defecto: generar token desde Authentication
    // usando generateToken(username) de TokenService
    // -------------------------------------------------
    default String generateToken(Authentication authentication) {
        return generateToken(authentication.getName());
    }
}
