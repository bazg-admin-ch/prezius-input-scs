package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Anforderung zum Anlegen eines neuen Fachlichen Kontextes in INPUT.")
record CreateContextRequestDto (String contextTypeId, String customerRef) {}