package ch.admin.bazg.prezius.input.domain.exception;

/**
 * Intentionally not a PreziusNotFoundException: the context may be created later, so the message must be retried.
 */
public class DocumentContextNotFoundException extends RuntimeException {

    public static final String TEMPLATE_MESSAGE = "Document context for correlationId %s does not exist yet";

    public DocumentContextNotFoundException(final String correlationId) {
        super(TEMPLATE_MESSAGE.formatted(correlationId));
    }
}
