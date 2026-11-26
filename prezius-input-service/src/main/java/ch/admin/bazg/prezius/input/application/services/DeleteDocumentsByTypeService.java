package ch.admin.bazg.prezius.input.application.services;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.DeleteDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Transactional
@RequiredArgsConstructor
@Service
public class DeleteDocumentsByTypeService {

    private final GetDocumentsPort getDocumentsPort;
    private final DeleteDocumentsPort deleteDocumentsPort;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;

    public void deleteDocumentsWithoutFiles(final String correlationId, final Set<DocumentType> documentTypes) {
        if (documentTypes.isEmpty()) {
            return;
        }

        getDocumentsPort.getAllByCorrelationIdAndTypes(correlationId, List.copyOf(documentTypes))
                .forEach(document -> deleteIfNoFilesUploaded(correlationId, document));
    }

    private void deleteIfNoFilesUploaded(final String correlationId, final Document document) {
        if (!document.getFiles().isEmpty()) {
            log.warn("Keeping document {} of type {} for correlationId {} because files were already uploaded", document.getId(), document.getDocType(), correlationId);
            return;
        }

        processExternalDocumentsPort.deleteDocument(correlationId, document.getId(), document.getBusinessPartnerId());
        deleteDocumentsPort.deleteById(document.getId());
        log.info("Deleted document {} of type {} for correlationId {}", document.getId(), document.getDocType(), correlationId);
    }
}
