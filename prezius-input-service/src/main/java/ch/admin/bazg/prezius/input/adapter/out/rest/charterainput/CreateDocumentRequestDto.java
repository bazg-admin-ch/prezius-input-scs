package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Creating a new document in a context")
record CreateDocumentRequestDto(String docTypeId, String description) {
}
