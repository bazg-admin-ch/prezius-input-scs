package ch.admin.bazg.prezius.input.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

import java.util.UUID;

public class FileNotFoundException extends PreziusNotFoundException {

    public static final String TEMPLATE_MESSAGE_ID = "File with id %s could not be found";
    public static final String TEMPLATE_MESSAGE_ID_WITH_CORRELATION_ID = "File not found for correlationId %s";

    public FileNotFoundException(final UUID id) {
        super(TEMPLATE_MESSAGE_ID.formatted(id));
    }

    public FileNotFoundException(final String correlationId) {
        super(TEMPLATE_MESSAGE_ID_WITH_CORRELATION_ID.formatted(correlationId));
    }

}
