package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import ch.admin.bazg.prezius.input.domain.File;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Creating a file")
record CreateFileRequestDto(
        @Schema(description = "File as base64 encoded string")
        @NotEmpty
        String content,
        @Schema(description = "Name of the file with file name extension")
        @NotEmpty
        @Pattern(regexp = File.DOCUMENT_NAME_REGEX)
        String documentName) {
}
