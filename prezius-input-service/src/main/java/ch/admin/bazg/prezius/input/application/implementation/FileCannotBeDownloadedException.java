package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

import java.util.UUID;

class FileCannotBeDownloadedException extends PreziusNotFoundException {

    public static final String TEMPLATE_MESSAGE_ID = "Content for file with id %s could not be downloaded";

    public FileCannotBeDownloadedException(final UUID id) {
        super(TEMPLATE_MESSAGE_ID.formatted(id));
    }

}
