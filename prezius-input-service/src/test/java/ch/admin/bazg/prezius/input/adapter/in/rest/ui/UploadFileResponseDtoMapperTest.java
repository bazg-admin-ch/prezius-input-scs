package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.api.ui.model.UploadFileRestDto;
import ch.admin.bazg.prezius.input.application.ports.in.UploadFileUseCase;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UploadFileResponseDtoMapperTest {

    private final UploadFileResponseDtoMapper mapper = new UploadFileResponseDtoMapperImpl();

    @Test
    void shouldMapOutputToFileDtoCorrectly() {
        final Document document = Document.builder().correlationId("correlation-123").build();

        final File file = FileGenerator.generate(f -> f.document(document));
        final UploadFileUseCase.Output output = new UploadFileUseCase.Output(document, file);

        final UploadFileRestDto dto = mapper.toDto(output);

        assertThat(dto).isNotNull();
        assertThat(dto.getCorrelationId()).isEqualTo(document.getCorrelationId());
        assertThat(dto.getDocumentId()).isEqualTo(document.getId());
        assertThat(dto.getFileId()).isEqualTo(file.getId());
        assertThat(dto.getFileName()).isEqualTo(file.getFileName());
        assertThat(dto.getFileSize()).isEqualTo(file.getFileSize());
    }

}