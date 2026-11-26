package ch.admin.bazg.prezius.input.adapter.out.jpa;

import ch.admin.bazg.prezius.input.application.ports.out.persistence.RegistrationDocumentLockPort;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class RegistrationDocumentLockJpaAdapter implements RegistrationDocumentLockPort {

    private final EntityManager entityManager;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean tryLock(final String registrationId) {
        // Hash collisions only serialize unrelated registrations; the lock is shared across service instances.
        return Boolean.TRUE.equals(entityManager.createNativeQuery(
                        "SELECT pg_try_advisory_xact_lock(hashtextextended(:lockName, 0))")
                .setParameter("lockName", "prezius-input:registration-documents:" + registrationId)
                .getSingleResult());
    }
}
