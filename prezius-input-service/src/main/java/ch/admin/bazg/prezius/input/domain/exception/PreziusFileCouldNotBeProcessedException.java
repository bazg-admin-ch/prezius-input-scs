package ch.admin.bazg.prezius.input.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusRuntimeException;

public class PreziusFileCouldNotBeProcessedException extends PreziusRuntimeException {
    public PreziusFileCouldNotBeProcessedException(final String message) {
        super(message);
    }

    public PreziusFileCouldNotBeProcessedException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
