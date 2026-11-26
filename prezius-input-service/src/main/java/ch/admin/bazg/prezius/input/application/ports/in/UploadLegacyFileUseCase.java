package ch.admin.bazg.prezius.input.application.ports.in;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

@Validated
public interface UploadLegacyFileUseCase {

    void process(@Valid @NotNull Input input);

    @Builder
    record Input(
            @NotNull DocumentType documentType,
            @NotBlank String correlationId,
            @NotBlank String legacyFileObjectKey
    ) {}
}
