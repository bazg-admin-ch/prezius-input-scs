package ch.admin.bazg.prezius.input.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

import java.util.UUID;

public class DocumentLockedException extends PreziusBusinessLogicException {

    public static final String TEMPLATE_MESSAGE = "Document with id %s is locked and cannot be modified";

    public DocumentLockedException(final UUID documentId) {
        super(TEMPLATE_MESSAGE.formatted(documentId));
    }
}
