package ch.admin.bazg.prezius.input.application.ports.in.query;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.Document;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

@Validated
public interface GetDocumentByTypeQuery {

    Document get(@NotBlank String correlationId, @NotNull DocumentType documentType, @NotNull AuthorizationInfo authorizationInfo);
}
