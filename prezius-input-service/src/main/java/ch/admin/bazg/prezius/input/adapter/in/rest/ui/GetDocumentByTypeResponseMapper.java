package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.api.ui.model.FileDto;
import ch.admin.bazg.prezius.input.api.ui.model.GetDocumentResponseDto;
import ch.admin.bazg.prezius.input.api.ui.model.GetDocumentsResponseDto;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetDocumentByTypeResponseMapper {

    default GetDocumentsResponseDto toResponseDtos(final Iterable<Document> documents) {
        final GetDocumentsResponseDto dto = new GetDocumentsResponseDto();
        dto.setDocuments(toDocumentList(documents));
        return dto;
    }

    List<GetDocumentResponseDto> toDocumentList(final Iterable<Document> documents);

    @Mapping(source = "id", target = "documentId")
    @Mapping(source = "docType", target = "documentType")
    GetDocumentResponseDto toResponseDto(final Document document);

    @Mapping(source = "id", target = "fileId")
    @Mapping(source = "document.id", target = "documentId")
    FileDto toFileDto(final File file);

}
