package ch.admin.bazg.prezius.input.application.implementation;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.DeleteFilePort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreDocumentPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
@RequiredArgsConstructor
@Component
@Transactional
@Slf4j
class ResetDocumentsHandler implements ResetDocumentsUseCase {

    private final GetDocumentsPort getDocumentsPort;
    private final StoreDocumentPort storeDocumentPort;
    private final DeleteFilePort deleteFilePort;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    @Override
    public void process(final String correlationId, final List<DocumentReset> documentResets) {
        final List<DocumentType> documentTypes = documentResets.stream().map(DocumentReset::documentType).toList();
        final List<Document> documents = getDocumentsPort.getAllByCorrelationIdAndTypes(correlationId, documentTypes);
        if (documents.isEmpty()) {
            return;
        }
        final Map<DocumentType, List<String>> fileNamesByDocumentType = mergeFileNamesByDocumentType(documentResets);

        documents.forEach(document -> resetDocument(document, fileNamesByDocumentType.get(document.getDocType())));
        storeDocumentPort.storeAll(documents);
        log.info("Reset document(s) {} for correlationId: {}", documentTypes, correlationId);
    }

    // An empty list means full reset; it wins over specific file names of the same document type.
    private Map<DocumentType, List<String>> mergeFileNamesByDocumentType(final List<DocumentReset> documentResets) {
        final Map<DocumentType, List<String>> fileNamesByDocumentType = new HashMap<>();
        documentResets.forEach(documentReset -> fileNamesByDocumentType.merge(
                documentReset.documentType(),
                isFullReset(documentReset.fileNames()) ? List.of() : documentReset.fileNames(),
                ResetDocumentsHandler::mergeFileNames));
        return fileNamesByDocumentType;
    }

    private static List<String> mergeFileNames(final List<String> first, final List<String> second) {
        if (isFullReset(first) || isFullReset(second)) {
            return List.of();
        }
        return Stream.concat(first.stream(), second.stream()).distinct().toList();
    }

    private static boolean isFullReset(final List<String> fileNames) {
        return fileNames == null || fileNames.isEmpty();
    }

    private void resetDocument(final Document document, final List<String> fileNames) {
        document.unlock();

        final List<File> filesToDelete = selectFilesToDelete(document, fileNames);
        document.getFiles().removeAll(filesToDelete);

        final boolean documentEmptied = document.getFiles().isEmpty();
        for (final File file : filesToDelete) {
            deleteFile(document, file, documentEmptied && file == filesToDelete.getLast());
        }
    }

    private List<File> selectFilesToDelete(final Document document, final List<String> fileNames) {
        if (fileNames == null || fileNames.isEmpty()) {
            // Full reset: delete all files of the document
            return List.copyOf(document.getFiles());
        }
        return document.getFiles().stream()
                .filter(file -> fileNames.contains(file.getFileName()))
                .toList();
    }

    private void deleteFile(final Document document, final File file, final boolean wasLastFileOfDocument) {
        processExternalDocumentsPort.deleteFile(document.getCorrelationId(), document.getId(), file.getId(), document.getBusinessPartnerId());
        deleteFilePort.delete(file);
        publishTransactionalEventsPort.sendFileDeletedEvent(file, wasLastFileOfDocument);
    }
}
