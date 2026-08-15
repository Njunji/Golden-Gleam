package com.zingo.integrations.zingoecommerce.order.domain.order.repository;

import com.zingo.integrations.zingoecommerce.order.domain.order.aggregate.RegistrationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface RegistrationSessionRepository extends JpaRepository<RegistrationSession, Long> {

    Optional<RegistrationSession> findByRegistrationToken(String registrationToken);

    Optional<RegistrationSession> findByPhoneNumber(String phoneNumber);

    // Cleanup job — delete expired sessions
    @Modifying
    @Query("DELETE FROM RegistrationSession r WHERE r.sessionExpiresAt < :now")
    void deleteAllExpired(Instant now);
}