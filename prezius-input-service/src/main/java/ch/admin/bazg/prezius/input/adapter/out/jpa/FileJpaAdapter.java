package ch.admin.bazg.prezius.input.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.DeleteFilePort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetFileCountPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetFilePort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreFilePort;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class FileJpaAdapter implements StoreFilePort, GetFilePort, GetFileCountPort, DeleteFilePort {

    private final FileRepository fileRepository;

    @Override
    public void store(final File file) {
        fileRepository.save(file);
    }

    @Override
    public void delete(final File file) {
        fileRepository.delete(file);
    }

    @Override
    @TransactionalReadReplica
    public Optional<File> findById(final UUID fileId) {
        return fileRepository.findById(fileId);
    }

    @TransactionalReadReplica
    public Optional<File> getLastByDocument(final String correlationId, final DocumentType documentType) {
        return fileRepository.findTopByDocument_CorrelationIdAndDocument_DocTypeOrderByCreatedAtDesc(correlationId, documentType);
    }

    @Override
    @TransactionalReadReplica
    public int getFileCount(final String correlationId, final List<DocumentType> documentTypes) {
        return fileRepository.countByDocument_CorrelationIdAndDocument_DocTypeIn(correlationId, documentTypes);
    }
}
