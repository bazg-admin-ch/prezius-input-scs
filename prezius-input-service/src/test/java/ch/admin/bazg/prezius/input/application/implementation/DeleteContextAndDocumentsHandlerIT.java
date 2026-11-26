package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DeleteContextAndDocumentsHandlerIT extends ITBase {

    private final DeleteContextAndDocumentsHandler handlerUnderTest;

    @MockitoBean
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;

    private File file1;
    private File file2;
    private File file3;
    private Document documentToDelete;
    private Document document2;
    private static final String POSITION_TO_DELETE_ID = "positionToDeleteId";
    private static final String BUSINESS_PARTNER_ID = "businessPartnerId";

    private static final int BEFORE_TOTAL_DOCUMENT_COUNT = 2;
    private static final int BEFORE_TOTAL_FILE_COUNT = 3;

    @BeforeEach
    void setup() {
        this.file1 = FileGenerator.generate(file -> file.fileName("file1.pdf").document(null));
        this.file2 = FileGenerator.generate(file -> file.fileName("file2.pdf").document(null));
        this.file3 = FileGenerator.generate(file -> file.fileName("file3.pdf").document(null));
        this.documentToDelete = this.storageHelper.store(this.documentGenerator.generate(document -> document
                        .files(List.of(file1, file2))
                        .correlationId(POSITION_TO_DELETE_ID)
                        .businessPartnerId(BUSINESS_PARTNER_ID)
        ));
        this.document2 = this.storageHelper.store(this.documentGenerator.generate(document -> document.files(List.of(file3))));
    }

    @Test
    void process_whenDocumentWithPositionIdExist_thenDeleteContext() {
        assertThat(this.documentRepository.count()).isEqualTo(BEFORE_TOTAL_DOCUMENT_COUNT);
        assertThat(this.fileRepository.count()).isEqualTo(BEFORE_TOTAL_FILE_COUNT);

        this.handlerUnderTest.process(POSITION_TO_DELETE_ID);

        final List<Document> documents = this.documentRepository.findAll();
        final List<File> files = this.fileRepository.findAll();

        assertThat(documents)
                .hasSize(BEFORE_TOTAL_DOCUMENT_COUNT - 1)
                .map(Document::getId)
                .doesNotContain(documentToDelete.getId())
                .contains(document2.getId());

        assertThat(files)
                .hasSize(BEFORE_TOTAL_FILE_COUNT - 2)
                .map(File::getId)
                .doesNotContain(file1.getId())
                .doesNotContain(file2.getId())
                .contains(file3.getId());

        verify(processExternalDocumentsPort).deleteContext(POSITION_TO_DELETE_ID, BUSINESS_PARTNER_ID);
    }

    @Test
    void process_whenDocumentWithPositionIdDontExist_thenDeleteAndCallNothing() {
        assertThat(this.documentRepository.count()).isEqualTo(BEFORE_TOTAL_DOCUMENT_COUNT);
        assertThat(this.fileRepository.count()).isEqualTo(BEFORE_TOTAL_FILE_COUNT);

        this.handlerUnderTest.process("positionDontExistId");

        assertThat(this.documentRepository.count()).isEqualTo(BEFORE_TOTAL_DOCUMENT_COUNT);
        assertThat(this.fileRepository.count()).isEqualTo(BEFORE_TOTAL_FILE_COUNT);

        verify(processExternalDocumentsPort, never()).deleteContext(any(), any());
    }
}
