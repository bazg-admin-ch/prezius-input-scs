package ch.admin.bazg.prezius.input.application.ports.in.query;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.input.domain.Document;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Map;

@Validated
public interface GetDocumentsQuery {

    List<Document> get(@NotBlank String correlationId, final Map<String, AuthorizationInfo> authorizationMap);
}
