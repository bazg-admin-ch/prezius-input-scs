package ch.admin.bazg.prezius.input.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.PreziusDocumentGroup;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.testenvironment.PersistenceITBase;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class FileJpaAdapterIT extends PersistenceITBase {

    private final FileJpaAdapter fileJpaAdapter;
    private final FileRepository fileRepository;
    private final DocumentRepository documentRepository;
    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void store_whenNoRelationToDocument_thenFileWithoutDocumentStored() {
        final var fileToStore = FileGenerator.generate(file -> file.document(null));
        fileJpaAdapter.store(fileToStore);
        final Optional<File> storedFile = fileRepository.findById(fileToStore.getId());
        assertThat(storedFile).isNotEmpty();
    }

    @Test
    void store_whenRelationToDocument_thenFileWithCorrectRelationToDocumentStored() {
        final var fileToStore = FileGenerator.generate();
        documentRepository.save(fileToStore.getDocument());
        fileJpaAdapter.store(fileToStore);
        final Optional<File> storedFile = fileRepository.findById(fileToStore.getId());
        assertThat(storedFile).isNotEmpty();
        assertThat(storedFile.get().getDocument().getId()).isEqualTo(fileToStore.getDocument().getId());
    }

    @Test
    void delete_whenFileExists_thenFileIsRemoved() {
        final File fileToDelete = FileGenerator.generate();
        documentRepository.save(fileToDelete.getDocument());
        fileRepository.save(fileToDelete);

        fileJpaAdapter.delete(fileToDelete);

        final Optional<File> deletedFile = fileRepository.findById(fileToDelete.getId());
        assertThat(deletedFile).isEmpty();
    }

    @Test
    void findById_whenFileExists_thenFileIsReturned() {
        final File fileToFind = FileGenerator.generate();
        documentRepository.save(fileToFind.getDocument());
        fileRepository.save(fileToFind);

        final Optional<File> result = fileJpaAdapter.findById(fileToFind.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(fileToFind.getId());
    }

    @Test
    void findById_whenFileDoesNotExist_thenEmptyIsReturned() {
        final UUID nonExistentId = UUID.randomUUID();

        final Optional<File> result = fileJpaAdapter.findById(nonExistentId);

        assertThat(result).isEmpty();
    }

    @Test
    void getFileCount_whenFilesExists_thenCountIsReturned() {
        final var files = List.of(FileGenerator.generate(), FileGenerator.generate(), FileGenerator.generate());
        final Document document = storageHelper.store(documentGenerator.generate(d -> d.files(files)));

        final int result = fileJpaAdapter.getFileCount(document.getCorrelationId(), List.of(document.getDocType()));

        assertThat(result).isEqualTo(3);
    }

    @Test
    void getFileCount_whenFilesForComplaintGroupExists_thenCountIsReturned() {
        final var correlationId = UUID.randomUUID().toString();
        final var files = List.of(FileGenerator.generate(), FileGenerator.generate(), FileGenerator.generate());
        storageHelper.store(documentGenerator.generate(d -> d.correlationId(correlationId).files(files).docType(DocumentType.COMPLAINT_PROTOCOL)));
        // not in complaint document type group
        storageHelper.store(documentGenerator.generate(d -> d.files(List.of(FileGenerator.generate())).correlationId(correlationId).docType(DocumentType.TEST_REPORT)));

        final int result = fileJpaAdapter.getFileCount(correlationId, PreziusDocumentGroup.COMPLAINT.getDocumentTypes());

        assertThat(result).isEqualTo(3);
    }

    @Test
    void getFileCount_whenFilesInPositionDocGroupExists_thenCountIsReturned() {
        final var correlationId = UUID.randomUUID().toString();
        storageHelper.store(documentGenerator.generate(d -> d.files(List.of(FileGenerator.generate())).correlationId(correlationId).docType(DocumentType.MATERIAL_CERTIFICATE)));
        storageHelper.store(documentGenerator.generate(d -> d.files(List.of(FileGenerator.generate())).correlationId(correlationId).docType(DocumentType.DRAWING)));
        storageHelper.store(documentGenerator.generate(d -> d.files(List.of(FileGenerator.generate())).correlationId(correlationId).docType(DocumentType.ADDITIONAL_DOCUMENT)));
        // not in position document type group
        storageHelper.store(documentGenerator.generate(d -> d.files(List.of(FileGenerator.generate())).correlationId(correlationId).docType(DocumentType.TEST_REPORT)));

        final int result = fileJpaAdapter.getFileCount(correlationId, PreziusDocumentGroup.POSITION.getDocumentTypes());

        assertThat(result).isEqualTo(3);
    }

    @Test
    void getLastByCorrelationId_whenFilesExist_thenReturnLast() {
        final String correlationId = UUID.randomUUID().toString();
        final DocumentType documentType = DocumentType.INVOICE;
        final File olderFile = FileGenerator.generate(f -> f.createdAt(LocalDateTime.now().minusDays(1)));
        final File latestFile = FileGenerator.generate(f -> f.createdAt(LocalDateTime.now()));
        storageHelper.store(documentGenerator.generate(d -> d.correlationId(correlationId).docType(documentType).files(List.of(olderFile, latestFile))));

        final var result = fileJpaAdapter.getLastByDocument(correlationId, documentType);

        assertThat(result)
                .isPresent()
                .map(File::getId)
                .contains(latestFile.getId());
    }

    @Test
    void getLastByDocument_whenFilesExistForWrongDocumentType_thenReturnEmpty() {
        final String correlationId = UUID.randomUUID().toString();
        final DocumentType documentType = DocumentType.TEST_REPORT;
        final File file = FileGenerator.generate(f -> f.createdAt(LocalDateTime.now()));
        storageHelper.store(documentGenerator.generate(d -> d.correlationId(correlationId).docType(DocumentType.ADDITIONAL_DOCUMENT).files(List.of(file))));

        final var result = fileJpaAdapter.getLastByDocument(correlationId, documentType);

        assertThat(result).isEmpty();
    }

    @Test
    void getLastByDocument_whenNoFilesExist_thenReturnEmpty() {
        final var result = fileJpaAdapter.getLastByDocument("correlationId", DocumentType.ANALYSIS_PROTOCOL);

        assertThat(result).isEmpty();
    }
}
