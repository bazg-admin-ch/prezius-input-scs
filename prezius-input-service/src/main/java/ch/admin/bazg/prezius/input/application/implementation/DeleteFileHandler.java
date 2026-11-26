package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.input.application.ports.in.DeleteFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.DeleteFilePort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetFilePort;
import ch.admin.bazg.prezius.input.application.services.DocumentAccessibilityService;
import ch.admin.bazg.prezius.input.config.FeatureFlags;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.DocumentLockedException;
import ch.admin.bazg.prezius.input.domain.exception.FileNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
@Component
@Transactional
class DeleteFileHandler implements DeleteFileUseCase {

    private final DocumentAccessibilityService documentAccessibilityService;
    private final GetFilePort getFilePort;
    private final DeleteFilePort deleteFilePort;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Override
    public void process(final UUID fileId, final Map<String, AuthorizationInfo> resourceAuthorizationInfoMap) {
        final File fileToDelete = getFileToDelete(fileId);

        this.documentAccessibilityService.validateAccessToDocumentForDocumentType(fileToDelete.getDocument(), resourceAuthorizationInfoMap);

        final Document relatedDocument = fileToDelete.getDocument();

        // Check if document is locked (only if feature flag is enabled)
        if (FeatureFlags.PREZIUS_3_0.isActive() && relatedDocument.isLocked()) {
            throw new DocumentLockedException(relatedDocument.getId());
        }

        processExternalDocumentsPort.deleteFile(
                relatedDocument.getCorrelationId(),
                relatedDocument.getId(),
                fileId,
                relatedDocument.getBusinessPartnerId());

        deleteFilePort.delete(fileToDelete);

        publishTransactionalEventsPort.sendFileDeletedEvent(fileToDelete, relatedDocument.getFiles().size() == 1);
        relatedDocument.getFiles().remove(fileToDelete);

    }

    private File getFileToDelete(final UUID fileId) {
        return getFilePort.findById(fileId).orElseThrow(() -> new FileNotFoundException(fileId));
    }
}
