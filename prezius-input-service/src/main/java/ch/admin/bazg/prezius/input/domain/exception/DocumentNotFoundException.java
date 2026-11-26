package ch.admin.bazg.prezius.input.domain.exception;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

import java.util.UUID;

public class DocumentNotFoundException extends PreziusNotFoundException {

    public static final String TEMPLATE_MESSAGE_ID = "Document with id %s could not be found";
    public static final String TEMPLATE_MESSAGE_CORR_ID_AND_TYPE = "Document with correlationId %s and documentType %s could not be found";

    public DocumentNotFoundException(final UUID id) {
        super(TEMPLATE_MESSAGE_ID.formatted(id));
    }

    public DocumentNotFoundException(final String correlationId, final DocumentType type) {
        super(TEMPLATE_MESSAGE_CORR_ID_AND_TYPE.formatted(correlationId, type));
    }
}
