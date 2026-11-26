package ch.admin.bazg.prezius.input.application.ports.in;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.Set;

@Validated
public interface AddDocumentsForExistingContextUseCase {

    void process(@Valid @NotNull Input input);

    record Input(
            @NotNull DocumentSource documentSource,
            @NotBlank String correlationId,
            @NotNull ControlOffice controlOffice,
            String businessPartnerId,
            String intermediaryBusinessPartnerId,
            @NotEmpty Set<DocumentType> documentTypes
    ) {

    }
}