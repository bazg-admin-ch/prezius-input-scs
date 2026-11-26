package ch.admin.bazg.prezius.input.application.ports.in;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.Set;

@Validated
public interface SynchronizeRequiredDocumentsUseCase {

    void process(@Valid @NotNull Input input);

    record Input(
            @NotBlank String correlationId,
            @NotBlank String businessPartnerId,
            @NotNull Set<DocumentType> requiredDocumentTypes
    ) {
    }
}
