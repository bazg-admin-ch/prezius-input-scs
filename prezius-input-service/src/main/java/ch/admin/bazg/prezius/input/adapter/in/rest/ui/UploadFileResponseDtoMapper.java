package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.api.ui.model.UploadFileRestDto;
import ch.admin.bazg.prezius.input.application.ports.in.UploadFileUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface UploadFileResponseDtoMapper {

    @Mapping(source = "document.correlationId", target = "correlationId")
    @Mapping(source = "document.id", target = "documentId")
    @Mapping(source = "file.id", target = "fileId")
    @Mapping(source = "file.fileName", target = "fileName")
    @Mapping(source = "file.fileSize", target = "fileSize")
    UploadFileRestDto toDto(UploadFileUseCase.Output output);

}
