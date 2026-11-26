package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.DownloadLastFileByDocumentUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetFilePort;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.FileNotFoundException;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@TransactionalReadReplica
class DownloadLastFileByDocumentHandler implements DownloadLastFileByDocumentUseCase {

    private final GetFilePort getFilePort;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Override
    public Output download(final String correlationId, final DocumentType documentType) {
        final File foundFile = getFilePort.getLastByDocument(correlationId, documentType)
                   .orElseThrow(() -> new FileNotFoundException(correlationId));

        final ProcessExternalDocumentsPort.Output downloadFile = processExternalDocumentsPort
                .downloadFile(foundFile.getDocument().getCorrelationId(),
                              foundFile.getDocument().getId(),
                              foundFile.getId(),
                              foundFile.getDocument().getBusinessPartnerId())
                .orElseThrow(() -> new FileCannotBeDownloadedException(foundFile.getId()));

        return new DownloadLastFileByDocumentUseCase.Output(downloadFile.contentType(), downloadFile.fileName(), downloadFile.fileContent());
    }
}
