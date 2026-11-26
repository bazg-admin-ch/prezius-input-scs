package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.in.DeleteContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.DeleteDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.joining;

@Component
@Transactional
@RequiredArgsConstructor
@Slf4j
class DeleteContextAndDocumentsHandler implements DeleteContextAndDocumentsUseCase {

    private final GetDocumentsPort getDocumentsPort;
    private final DeleteDocumentsPort deleteDocumentsPort;
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Override
    public void process(final String correlationId) {

        final List<Document> documentsToDelete = getDocumentsPort.getAllByCorrelationId(correlationId);

        if (documentsToDelete.isEmpty()) {
            return;
        }

        deleteDocumentsPort.deleteAllByCorrelationId(correlationId);

        final String businessPartnerId = documentsToDelete.getFirst().getBusinessPartnerId();
        processExternalDocumentsPort.deleteContext(correlationId, businessPartnerId);

        documentsToDelete.forEach(document -> {
            final String fileIds = document.getFiles().stream().map(File::getId).map(UUID::toString).collect(joining(", "));
            log.info("Deleted context with document {} and files: {}", document.getId(), fileIds);
        });
    }
}
