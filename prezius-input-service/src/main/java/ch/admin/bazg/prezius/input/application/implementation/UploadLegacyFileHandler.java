package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.in.UploadLegacyFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.files.GetObjectPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreFilePort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.DocumentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;

@RequiredArgsConstructor
@Component
@Transactional
class UploadLegacyFileHandler implements UploadLegacyFileUseCase {

    private final GetDocumentsPort getDocumentsPort;
    private final GetObjectPort getObjectPort;
    private final StoreFilePort storeFilePort;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Override
    public void process(final Input input) {
        final Document retrievedDocument = getDocumentsPort.getByCorrelationIdAndType(input.correlationId(), input.documentType())
                                                           .orElseThrow(() -> new DocumentNotFoundException(input.correlationId(), input.documentType()));
        final byte[] legacyObjectByteArray = getObjectPort.getObject(input.legacyFileObjectKey());
        final String fileName = "%s_%s.pdf".formatted(input.documentType().name().toLowerCase(), input.correlationId());
        final File createdFile = File.createNew(fileName, (long) legacyObjectByteArray.length, retrievedDocument);
        storeFilePort.store(createdFile);
        processExternalDocumentsPort.uploadFile(retrievedDocument.getCorrelationId(),
                                                retrievedDocument.getId(),
                                                createdFile.getId(),
                                                retrievedDocument.getBusinessPartnerId(),
                                                Base64.getEncoder().encodeToString(legacyObjectByteArray),
                                                fileName);
        publishTransactionalEventsPort.sendFileUploadedEvent(createdFile);
    }
}
