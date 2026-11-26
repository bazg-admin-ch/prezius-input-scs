package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.input.application.ports.in.UploadFileUseCase;
import ch.admin.bazg.prezius.input.domain.exception.PreziusFileCouldNotBeProcessedException;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Mapper(componentModel = "spring")
interface UploadFileInputMapper {

    @Mapping(source = "documentId", target = "documentId")
    @Mapping(source = "file", target = "fileContent")
    @Mapping(source = "file.originalFilename", target = "fileName")
    @Mapping(source = "file.size", target = "fileSize")
    @Mapping(source = "resourceAuthorizationInfoMap", target = "resourceAuthorizationInfoMap")
    @Mapping(source = "publishForBusinessPartner", target = "publishForBusinessPartner", defaultValue = "false")
    UploadFileUseCase.Input toInput(final UUID documentId,
                                    final MultipartFile file,
                                    final Map<String, AuthorizationInfo> resourceAuthorizationInfoMap,
                                    final Boolean publishForBusinessPartner);

    default UploadFileUseCase.Input toInput(final UUID documentId,
                                            final MultipartFile file,
                                            final Map<String, AuthorizationInfo> resourceAuthorizationInfoMap) {
        return toInput(documentId, file, resourceAuthorizationInfoMap, false);
    }

    static String toFileContent(final MultipartFile multipartFile) {
        try (
                InputStream inputStream = multipartFile.getInputStream();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()
        ) {
            byte[] buffer = new byte[8192]; // 8 KB buffer is usually sufficient
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
            return Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
        } catch (IOException e) {
            throw new PreziusFileCouldNotBeProcessedException("Failed to read and encode file", e);
        }
    }

}
