package ch.admin.bazg.prezius.input.application.ports.in;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
public interface ResetDocumentsUseCase {

    void process(@NotNull String correlationId, @NotEmpty @Valid List<DocumentReset> documentResets);

    /**
     * @param fileNames if null or empty, all files of the document type are deleted (full reset).
     *                  If specific file names are given, only those files are deleted.
     */
    record DocumentReset(@NotNull DocumentType documentType, List<String> fileNames) {
    }

}

