package ch.admin.bazg.prezius.input.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;

@RequiredArgsConstructor
@Getter
public enum PreziusDocumentGroup {
    POSITION(List.of(
            DocumentType.MATERIAL_CERTIFICATE,
            DocumentType.DRAWING,
            DocumentType.ADDITIONAL_DOCUMENT
    )),

    COMPLAINT(List.of(
            DocumentType.COMPLAINT_PROTOCOL
    ));

    private final List<DocumentType> documentTypes;

}
