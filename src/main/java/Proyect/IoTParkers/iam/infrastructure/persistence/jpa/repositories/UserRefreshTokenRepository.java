package Proyect.IoTParkers.iam.infrastructure.persistence.jpa.repositories;

import Proyect.IoTParkers.iam.domain.model.entities.UserRefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRefreshTokenRepository extends JpaRepository<UserRefreshToken, Long> {

    Optional<UserRefreshToken> findByJtiHash(String jtiHash);

    List<UserRefreshToken> findAllByUserIdAndRevokedFalseAndExpiresAtAfter(Long userId, Instant now);
}
