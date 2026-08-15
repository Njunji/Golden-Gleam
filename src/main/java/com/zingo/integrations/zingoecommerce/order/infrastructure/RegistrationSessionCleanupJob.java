package com.zingo.integrations.zingoecommerce.order.infrastructure;

import com.zingo.integrations.zingoecommerce.order.domain.order.repository.RegistrationSessionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class RegistrationSessionCleanupJob {

    private final RegistrationSessionRepository sessionRepository;

    public RegistrationSessionCleanupJob(RegistrationSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Scheduled(fixedRate = 600_000) // runs every 10 minutes
    @Transactional
    public void deleteExpiredSessions() {
        sessionRepository.deleteAllExpired(Instant.now());
    }
}