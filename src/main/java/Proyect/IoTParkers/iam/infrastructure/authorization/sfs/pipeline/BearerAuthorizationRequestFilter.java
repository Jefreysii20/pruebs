package Proyect.IoTParkers.iam.infrastructure.authorization.sfs.pipeline;

import Proyect.IoTParkers.iam.infrastructure.authorization.sfs.model.UsernamePasswordAuthenticationTokenBuilder;
import Proyect.IoTParkers.iam.infrastructure.persistence.jpa.repositories.RevokedTokenRepository;
import Proyect.IoTParkers.iam.infrastructure.tokens.jwt.BearerTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.lang.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Bearer Authorization Request Filter.
 * <p>
 * Filtra las requests, valida el JWT y verifica si el token está revocado
 * consultando la tabla revoked_tokens.
 * </p>
 */
public class BearerAuthorizationRequestFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(BearerAuthorizationRequestFilter.class);

    private final BearerTokenService tokenService;
    private final RevokedTokenRepository revokedTokenRepository;

    @Qualifier("defaultUserDetailsService")
    private final UserDetailsService userDetailsService;

    public BearerAuthorizationRequestFilter(BearerTokenService tokenService,
                                            RevokedTokenRepository revokedTokenRepository,
                                            UserDetailsService userDetailsService) {
        this.tokenService = tokenService;
        this.revokedTokenRepository = revokedTokenRepository;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {

            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                String token = tokenService.getBearerTokenFrom(request);
                if (token != null && tokenService.validateToken(token)) {

                    // Aceptar solo ACCESS (por si alguien manda un refresh en Authorization)
                    if (!tokenService.isRefreshToken(token)) {

                        String jti = tokenService.getJti(token);
                        String jtiHash = sha256Hex(jti);

                        if (revokedTokenRepository.existsByJtiHash(jtiHash)) {
                            LOGGER.info("Access token revocado (jti: {}).", jti);
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            return;
                        }

                        String email = tokenService.getUsernameFromToken(token);
                        var userDetails = userDetailsService.loadUserByUsername(email);
                        SecurityContextHolder.getContext().setAuthentication(
                                UsernamePasswordAuthenticationTokenBuilder.build(userDetails, request)
                        );
                    } else {
                        LOGGER.debug("A refresh token was received in Authorization. Ignoring for authentication.");
                    }
                } else {
                    LOGGER.debug("No token or invalid token.");
                }
            }
        } catch (Exception e) {
            LOGGER.error("Authentication could not be established: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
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
