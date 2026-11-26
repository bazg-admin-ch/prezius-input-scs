package ch.admin.bazg.prezius.input.application.ports.out.persistence;

public interface RegistrationDocumentLockPort {

    /** Try to protect document initialization for this registration until the current transaction ends. */
    boolean tryLock(String registrationId);
}
