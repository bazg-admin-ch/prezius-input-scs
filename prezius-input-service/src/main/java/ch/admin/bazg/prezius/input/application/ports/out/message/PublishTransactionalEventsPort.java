package ch.admin.bazg.prezius.input.application.ports.out.message;

import ch.admin.bazg.prezius.input.domain.File;

public interface PublishTransactionalEventsPort {

    void sendFileUploadedEvent(File file, boolean publishForBusinessPartner);

    default void sendFileUploadedEvent(final File file) {
        sendFileUploadedEvent(file, false);
    }

    void sendFileDeletedEvent(File file, boolean wasLastFileOfDocument);
}
