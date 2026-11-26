package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.input.application.ports.in.DownloadFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetFilePort;
import ch.admin.bazg.prezius.input.application.services.DocumentAccessibilityService;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.FileNotFoundException;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class DownloadFileHandler implements DownloadFileUseCase {

    private final GetFilePort getFilePort;
    private final DocumentAccessibilityService accessibilityService;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Override
    public Output process(final UUID fileId, final Map<String, AuthorizationInfo> resourceAuthorizationInfoMap, final boolean canAccessAll) {
        final File file = getFilePort.findById(fileId).orElseThrow(() -> new FileNotFoundException(fileId));
        if (!canAccessAll) {
            accessibilityService.validateAccessToDocumentForDocumentType(file.getDocument(), resourceAuthorizationInfoMap);
        }

        final ProcessExternalDocumentsPort.Output downloadFile = processExternalDocumentsPort.downloadFile(file.getDocument().getCorrelationId(),
                                                                                                                     file.getDocument().getId(),
                                                                                                                     fileId,
                                                                                                                     file.getDocument().getBusinessPartnerId())
                .orElseThrow(() -> new FileCannotBeDownloadedException(fileId));

        return new Output(downloadFile.contentType(), downloadFile.fileName(), downloadFile.fileContent());
    }
}
