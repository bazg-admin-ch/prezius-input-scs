package ch.admin.bazg.prezius.input.domain.exception;

/** Runtime exception deliberately classified as temporary by the existing Prezius message consumer. */
public class RegistrationDocumentCreationInProgressException extends RuntimeException {

    public RegistrationDocumentCreationInProgressException(final String registrationId) {
        super("Registration document for registration %s is currently being processed; retry later.".formatted(registrationId));
    }
}
