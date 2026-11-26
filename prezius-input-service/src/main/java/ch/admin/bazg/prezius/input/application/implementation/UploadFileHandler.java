package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.in.UploadFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreFilePort;
import ch.admin.bazg.prezius.input.application.services.DocumentAccessibilityService;
import ch.admin.bazg.prezius.input.config.FeatureFlags;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.DocumentLockedException;
import ch.admin.bazg.prezius.input.domain.exception.DocumentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Component
@Transactional
class UploadFileHandler implements UploadFileUseCase {

    private final GetDocumentsPort getDocumentsPort;
    private final DocumentAccessibilityService documentAccessibilityService;
    private final StoreFilePort storeFilePort;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Override
    public Output process(final Input input) {
        final Document document = getDocumentById(input.documentId());
        documentAccessibilityService.validateAccessToDocumentForDocumentType(document, input.resourceAuthorizationInfoMap());

        // Check if document is locked (only if feature flag is enabled)
        if (FeatureFlags.PREZIUS_3_0.isActive() && document.isLocked()) {
            throw new DocumentLockedException(document.getId());
        }

        final String sanitizedFileName = sanitizeFileName(input.fileName());
        final File file = createAndPersistFile(sanitizedFileName, input.fileSize(), document);
        uploadFile(input.fileContent(), sanitizedFileName, document, file);

        publishTransactionalEventsPort.sendFileUploadedEvent(file, input.publishForBusinessPartner());
        return new Output(document, file);

    }

    protected Document getDocumentById(final UUID documentId) {
        return getDocumentsPort.findById(documentId)
                               .orElseThrow(() -> new DocumentNotFoundException(documentId));
    }

    protected File createAndPersistFile(final String fileName, final Long fileSize, final Document document) {
        final File file = File.createNew(fileName, fileSize, document);
        storeFilePort.store(file);
        return file;
    }

    protected void uploadFile(final String fileContent, final String fileName, final Document document, final File file) {
        processExternalDocumentsPort.uploadFile(document.getCorrelationId(), document.getId(), file.getId(), document.getBusinessPartnerId(), fileContent, fileName);
    }

    static String sanitizeFileName(final String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return fileName;
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex <= 0) {
            return truncate(fileName.replaceAll("[^\\w\\-\\s ]", ""), 200);
        }
        String sanitizedName = fileName.substring(0, lastDotIndex).replaceAll("[^\\w\\-\\s ]", "");
        if (sanitizedName.isEmpty()) {
            sanitizedName = "file";
        }
        sanitizedName = truncate(sanitizedName, 200);
        String sanitizedExtension = truncate(fileName.substring(lastDotIndex + 1).replaceAll("[^a-zA-Z0-9]", ""), 10);
        if (sanitizedExtension.isEmpty()) {
            return sanitizedName;
        }
        return sanitizedName + "." + sanitizedExtension;
    }

    private static String truncate(final String s, final int maxLength) {
        return s.length() > maxLength ? s.substring(0, maxLength) : s;
    }
}
