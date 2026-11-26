package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.api.ui.model.GetDocumentResponseDto;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {GetDocumentByTypeResponseMapperImpl.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetDocumentByTypeResponseMapperTest {

    private final GetDocumentByTypeResponseMapper mapperUnderTest;
    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void toResponseDto_whenCalled_thenReturnMapped() {
        final var file = FileGenerator.generate(f -> f.fileName("file.pdf").fileSize(4L));
        final var document = documentGenerator.generate(
                d -> d
                        .correlationId(UUID.randomUUID().toString())
                        .docType(DocumentType.IMAGE)
                        .files(List.of(file)));

        final var mapped = mapperUnderTest.toResponseDto(document);

        assertThat(mapped.getDocumentId()).isEqualTo(document.getId());
        assertThat(mapped.getDocumentType()).isEqualTo(GetDocumentResponseDto.DocumentTypeEnum.IMAGE);
        assertThat(mapped.getFiles()).hasSize(1);
        assertThat(mapped.getFiles().getFirst().getFileId()).isEqualTo(file.getId());
        assertThat(mapped.getFiles().getFirst().getDocumentId()).isEqualTo(document.getId());
        assertThat(mapped.getFiles().getFirst().getFileName()).isEqualTo(document.getFiles().getFirst().getFileName());
        assertThat(mapped.getFiles().getFirst().getFileSize()).isEqualTo(document.getFiles().getFirst().getFileSize());
    }

    @Test
    void toResponseDtos_whenCalled_thenReturnMappedList() {
        final var file1 = FileGenerator.generate(f -> f.fileName("file1.pdf").fileSize(10L));
        final var file2 = FileGenerator.generate(f -> f.fileName("file2.pdf").fileSize(20L));
        final var document1 = documentGenerator.generate(
                d -> d
                        .correlationId(UUID.randomUUID().toString())
                        .docType(DocumentType.MATERIAL_CERTIFICATE)
                        .files(List.of(file1)));
        final var document2 = documentGenerator.generate(
                d -> d
                        .correlationId(UUID.randomUUID().toString())
                        .docType(DocumentType.INVOICE)
                        .files(List.of(file2)));

        final var mapped = mapperUnderTest.toResponseDtos(List.of(document1, document2));

        assertThat(mapped.getDocuments()).hasSize(2);
        assertThat(mapped.getDocuments().get(0).getDocumentId()).isEqualTo(document1.getId());
        assertThat(mapped.getDocuments().get(0).getDocumentType()).isEqualTo(GetDocumentResponseDto.DocumentTypeEnum.MATERIAL_CERTIFICATE);
        assertThat(mapped.getDocuments().get(1).getDocumentId()).isEqualTo(document2.getId());
        assertThat(mapped.getDocuments().get(1).getDocumentType()).isEqualTo(GetDocumentResponseDto.DocumentTypeEnum.INVOICE);
    }

    @Test
    void toResponseDtos_whenEmptyList_thenReturnEmptyList() {
        final var mapped = mapperUnderTest.toResponseDtos(List.of());

        assertThat(mapped.getDocuments()).isEmpty();
    }

}