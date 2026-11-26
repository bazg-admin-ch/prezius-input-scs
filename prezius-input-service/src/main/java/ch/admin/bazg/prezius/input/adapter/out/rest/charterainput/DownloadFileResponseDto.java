package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "File")
record DownloadFileResponseDto(DocumentFileDto fileInfo, String content) {

    @Builder
    @Schema(description = "Metainformationen eines Files in einem fachlichen Kontext")
    record DocumentFileDto(
            String fileId,
            MimeTypeDto mimeType,
            String fileName,
            String userId,
            LocalDateTime fileStoredAt) {}

    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(description = "DocRequestDto, contains the Context & DocFiles values.")
    public record MimeTypeDto(
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "mime-id (eg PDF, XML)")
            @NotBlank
            String mimeId,

            @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "mime-type (eg. application/xml, application)")
            @NotBlank
            String mimeType,

            @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "fileExtension")
            @NotBlank
            String fileExtension) {

    }
}
