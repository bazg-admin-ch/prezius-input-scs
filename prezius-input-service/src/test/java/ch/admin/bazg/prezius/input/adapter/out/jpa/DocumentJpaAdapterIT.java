package ch.admin.bazg.prezius.input.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.testenvironment.PersistenceITBase;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DocumentJpaAdapterIT extends PersistenceITBase {

    private final DocumentJpaAdapter adapterUnderTest;

    private final DocumentRepository documentRepository;
    private final FileRepository fileRepository;
    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    private File file1;
    private File file2;
    private File file3;
    private Document document1;
    private Document document2;
    private static final String POSITION_TO_DELETE_ID = "positionToDeleteId";

    private static final int BEFORE_TOTAL_DOCUMENT_COUNT = 3;
    private static final int BEFORE_TOTAL_FILE_COUNT = 3;

    @BeforeEach
    void setup() {
        file1 = FileGenerator.generate(file -> file.fileName("file1.pdf"));
        file2 = FileGenerator.generate(file -> file.fileName("file2.pdf"));
        file3 = FileGenerator.generate(file -> file.fileName("file3.pdf"));
        document1 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .docType(DocumentType.DRAWING)
                .files(List.of(file1, file2))
                .correlationId(POSITION_TO_DELETE_ID)
                                                                            ));
        document2 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .docType(DocumentType.CERTIFICATE_REPORT)
                .files(List.of(file3))
                                                                            ));
        this.storageHelper.store(this.documentGenerator.generate());
    }

    @Test
    void getAllByCorrelationId_whenCallWithPositionId_thenReceiveAllDocumentsWhichContainsThisPositionId() {
        assertThat(this.documentRepository.count()).isEqualTo(BEFORE_TOTAL_DOCUMENT_COUNT);
        assertThat(this.fileRepository.count()).isEqualTo(BEFORE_TOTAL_FILE_COUNT);

        final List<Document> documents = adapterUnderTest.getAllByCorrelationId(POSITION_TO_DELETE_ID);

        assertThat(documents)
                .hasSize(1)
                .usingRecursiveFieldByFieldElementComparator()
                .contains(document1);

        assertThat(documents.getFirst().getFiles())
                .usingRecursiveFieldByFieldElementComparator()
                .contains(file1)
                .contains(file2)
                .doesNotContain(file3);

    }

    @Test
    void deleteAllByCorrelationId_whenCallWithPositionId_thenDeleteDocumentAndFilesCorrespondingToThisPositionId() {
        assertThat(this.documentRepository.count()).isEqualTo(BEFORE_TOTAL_DOCUMENT_COUNT);
        assertThat(this.fileRepository.count()).isEqualTo(BEFORE_TOTAL_FILE_COUNT);

        adapterUnderTest.deleteAllByCorrelationId(POSITION_TO_DELETE_ID);

        final List<Document> documents = this.documentRepository.findAll();
        final List<File> files = this.fileRepository.findAll();

        assertThat(documents)
                .hasSize(BEFORE_TOTAL_DOCUMENT_COUNT - 1)
                .usingRecursiveFieldByFieldElementComparator()
                .doesNotContain(document1)
                .contains(document2);

        assertThat(files)
                .hasSize(BEFORE_TOTAL_FILE_COUNT - 2)
                .usingRecursiveFieldByFieldElementComparator()
                .doesNotContain(file1)
                .doesNotContain(file2)
                .contains(file3);
    }

    @Test
    void getByCorrelationIdAndType_whenExist_thenReturnDocument() {
        final var found = adapterUnderTest.getByCorrelationIdAndType(document1.getCorrelationId(), document1.getDocType());

        assertThat(found)
                .isPresent()
                .map(Document::getId)
                .contains(document1.getId());
    }

    @Test
    void getByCorrelationIdAndType_whenDoesNotExist_thenReturnEmpty() {
        final var found = adapterUnderTest.getByCorrelationIdAndType("corrId", document1.getDocType());

        assertThat(found)
                .isEmpty();
    }

    @Test
    void findById_whenExist_thenReturnDocument() {
        final var found = adapterUnderTest.findById(document1.getId());

        assertThat(found)
                .isPresent()
                .map(Document::getId)
                .contains(document1.getId());
    }

    @Test
    void findById_whenDoesNotExist_thenReturnEmpty() {
        final var found = adapterUnderTest.findById(UUID.randomUUID());

        assertThat(found)
                .isEmpty();
    }

    @Test
    void storeAll_whenTwoDocumentsPassed_thenStoreBoth() {
        assertThat(this.documentRepository.count()).isEqualTo(BEFORE_TOTAL_DOCUMENT_COUNT);
        final var documentA = this.documentGenerator.generate(document -> document.docType(DocumentType.CERTIFICATE_REPORT));
        final var documentB = this.documentGenerator.generate(document -> document.docType(DocumentType.MATERIAL_CERTIFICATE));

        adapterUnderTest.storeAll(List.of(documentA, documentB));

        assertThat(this.documentRepository.count()).isEqualTo(BEFORE_TOTAL_DOCUMENT_COUNT + 2);
    }

    @Test
    void getAllByCorrelationId_whenDocumentsHaveDisplayOrder_thenReturnOrderedByDisplayOrderAsc() {
        final String correlationId = "correlation-order-test";
        
        // Create documents with different displayOrder values
        // EXTRACT_OF_COMMERCIAL_REGISTER has displayOrder = 1
        final var doc1 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.EXTRACT_OF_COMMERCIAL_REGISTER)
                .displayOrder(1)));
        
        // MARK_IMAGE has displayOrder = 2
        final var doc2 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.MARK_IMAGE)
                .displayOrder(2)));
        
        // PHYSICAL_MARK_IMAGE has displayOrder = 3
        final var doc3 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.PHYSICAL_MARK_IMAGE)
                .displayOrder(3)));

        final List<Document> documents = adapterUnderTest.getAllByCorrelationId(correlationId);

        assertThat(documents)
                .hasSize(3)
                .extracting(Document::getId)
                .containsExactly(doc1.getId(), doc2.getId(), doc3.getId());
        
        assertThat(documents)
                .extracting(Document::getDisplayOrder)
                .containsExactly(1, 2, 3);
    }

    @Test
    void getAllByCorrelationId_whenDocumentsHaveNullDisplayOrder_thenReturnThemLast() {
        final String correlationId = "correlation-null-order-test";
        
        // Create documents with null displayOrder
        final var docNull1 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.MATERIAL_CERTIFICATE)
                .displayOrder(null)));
        
        final var docNull2 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.CERTIFICATE_REPORT)
                .displayOrder(null)));

        final List<Document> documents = adapterUnderTest.getAllByCorrelationId(correlationId);

        assertThat(documents)
                .hasSize(2)
                .extracting(Document::getDisplayOrder)
                .containsExactly(null, null);
        
        // Both documents should be returned, order among nulls is not guaranteed but they should be there
        assertThat(documents)
                .extracting(Document::getId)
                .containsExactlyInAnyOrder(docNull1.getId(), docNull2.getId());
    }

    @Test
    void getAllByCorrelationId_whenDocumentsHaveMixedDisplayOrder_thenReturnOrderedWithNullsLast() {
        final String correlationId = "correlation-mixed-order-test";
        
        // Create documents with mixed displayOrder values using DocumentTypes that have null displayOrder by default
        // Then we manually set them to specific values
        final var doc1 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.MATERIAL_CERTIFICATE) // Has null displayOrder by default
                .displayOrder(10)));
        
        final var docNull = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.CERTIFICATE_REPORT) // Has null displayOrder by default
                .displayOrder(null)));
        
        final var doc2 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.DRAWING) // Has null displayOrder by default
                .displayOrder(20)));
        
        final var docNull2 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.IMAGE) // Has null displayOrder by default
                .displayOrder(null)));
        
        final var doc3 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.ADDITIONAL_DOCUMENT) // Has null displayOrder by default
                .displayOrder(30)));

        final List<Document> documents = adapterUnderTest.getAllByCorrelationId(correlationId);

        assertThat(documents)
                .hasSize(5);
        
        // First three should be ordered documents (10, 20, 30)
        assertThat(documents.subList(0, 3))
                .extracting(Document::getId)
                .containsExactly(doc1.getId(), doc2.getId(), doc3.getId());
        
        assertThat(documents.subList(0, 3))
                .extracting(Document::getDisplayOrder)
                .containsExactly(10, 20, 30);
        
        // Last two should be null displayOrder documents (order among nulls not guaranteed)
        assertThat(documents.subList(3, 5))
                .extracting(Document::getDisplayOrder)
                .containsExactly(null, null);
        
        assertThat(documents.subList(3, 5))
                .extracting(Document::getId)
                .containsExactlyInAnyOrder(docNull.getId(), docNull2.getId());
    }

    @Test
    void getAllByCorrelationId_whenAllDocumentsHaveNullDisplayOrder_thenReturnAllDocuments() {
        final String correlationId = "correlation-all-null-test";
        
        // Create multiple documents with null displayOrder
        final var docNull1 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.MATERIAL_CERTIFICATE)
                .displayOrder(null)));
        
        final var docNull2 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.CERTIFICATE_REPORT)
                .displayOrder(null)));
        
        final var docNull3 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.DRAWING)
                .displayOrder(null)));

        final List<Document> documents = adapterUnderTest.getAllByCorrelationId(correlationId);

        assertThat(documents)
                .hasSize(3)
                .extracting(Document::getDisplayOrder)
                .containsExactly(null, null, null);
        
        assertThat(documents)
                .extracting(Document::getId)
                .containsExactlyInAnyOrder(docNull1.getId(), docNull2.getId(), docNull3.getId());
    }

    @Test
    void getAllByCorrelationId_whenDisplayOrderIsNotSequential_thenReturnOrderedAsc() {
        final String correlationId = "correlation-non-sequential-test";
        
        // Create documents with non-sequential displayOrder values (5, 10, 15)
        final var doc5 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.MATERIAL_CERTIFICATE)
                .displayOrder(5)));
        
        final var doc10 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.CERTIFICATE_REPORT)
                .displayOrder(10)));
        
        final var doc15 = this.storageHelper.store(this.documentGenerator.generate(document -> document
                .correlationId(correlationId)
                .docType(DocumentType.DRAWING)
                .displayOrder(15)));

        final List<Document> documents = adapterUnderTest.getAllByCorrelationId(correlationId);

        assertThat(documents)
                .hasSize(3)
                .extracting(Document::getId)
                .containsExactly(doc5.getId(), doc10.getId(), doc15.getId());
        
        assertThat(documents)
                .extracting(Document::getDisplayOrder)
                .containsExactly(5, 10, 15);
    }
}
