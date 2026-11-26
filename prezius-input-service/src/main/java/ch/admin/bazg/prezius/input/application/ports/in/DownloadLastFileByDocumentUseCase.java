package ch.admin.bazg.prezius.input.application.ports.in;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

@Validated
public interface DownloadLastFileByDocumentUseCase {

    Output download(@NotEmpty String correlationId, @NotNull DocumentType documentType);

    record Output(String contentType, String fileName, String fileContent) {}
}
