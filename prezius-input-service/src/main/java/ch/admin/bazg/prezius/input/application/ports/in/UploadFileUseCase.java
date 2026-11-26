package ch.admin.bazg.prezius.input.application.ports.in;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.UUID;

@Validated
public interface UploadFileUseCase {

    Output process(@Valid @NotNull Input input);


    @Builder
    record Input(
            @NotNull UUID documentId,
            @NotNull String fileContent,
            @NotNull String fileName,
            @NotNull Long fileSize,
            @NotNull Map<String, AuthorizationInfo> resourceAuthorizationInfoMap,
            boolean publishForBusinessPartner
    ) {}

    record Output(Document document, File file) {}

}
