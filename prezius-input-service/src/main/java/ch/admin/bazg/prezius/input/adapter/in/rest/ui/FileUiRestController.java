package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.api.ui.api.FilesApi;
import ch.admin.bazg.prezius.input.api.ui.model.UploadFileRestDto;
import ch.admin.bazg.prezius.input.application.ports.in.DeleteFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.DownloadFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.UploadFileUseCase;
import ch.admin.bazg.prezius.input.domain.File;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
class FileUiRestController implements FilesApi {

    private final ResourceAuthorizationInfoMapService authorizationInfoMapService;
    private final ResourceAuthorizationInfoMapService authorizationService;
    private final DeleteFileUseCase deleteFileUseCase;
    private final DownloadFileUseCase downloadFileUseCase;
    private final UploadFileUseCase uploadFileUseCase;
    private final UploadFileInputMapper inputMapper;
    private final UploadFileResponseDtoMapper responseDtoMapper;
    private static final String UPLOAD_OPERATION = "upload";
    private static final String DELETE_OPERATION = "delete";
    private static final String READ_OPERATION = "read";

    @Override
    @PreAuthorize("""
                hasRole('certificate', 'delete') || hasRole('drawing', 'delete') || hasRole('document', 'delete')
                || hasRole('report', 'delete') || hasRole('invoice', 'delete') || hasRole('complaint', 'delete')
                || hasRole('image', 'delete') || hasRole('application-document', 'delete') || hasRole('registration-document', 'delete')
                || hasRole('audit-document', 'delete') || hasRole('audit-report', 'delete')
            """)
    public ResponseEntity<Void> deleteFile(final UUID fileId) {
        deleteFileUseCase.process(fileId, authorizationInfoMapService.getResourceAuthorizationInfoMap(DELETE_OPERATION));
        return ResponseEntity.ok().build();
    }

    @Override
    @PreAuthorize("""
                hasRole('certificate', 'read') || hasRole('drawing', 'read') || hasRole('document', 'read')
                || hasRole('report', 'read') || hasRole('invoice', 'read') || hasRole('complaint', 'read')
                || hasRole('image', 'read') || hasRole('application-document', 'read') || hasRole('registration-document', 'read')
                || hasRole('audit-document', 'read') || hasRole('audit-report', 'read')
            """)
    public ResponseEntity<Resource> downloadFile(final UUID fileId) {

        final DownloadFileUseCase.Output output = downloadFileUseCase.process(fileId, authorizationService.getResourceAuthorizationInfoMap(READ_OPERATION), false);
        if (output.fileContent() == null) {
            return ResponseEntity.notFound().build();
        }

        final ByteArrayResource resource = new ByteArrayResource(Base64.getDecoder().decode(output.fileContent()));
        final HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("Content-Type", output.contentType());
        responseHeaders.add(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, HttpHeaders.CONTENT_DISPOSITION);
        responseHeaders.setContentDisposition(ContentDisposition.attachment().filename(output.fileName()).build());

        return ResponseEntity.ok()
                             .contentLength(resource.contentLength())
                             .headers(responseHeaders)
                             .body(resource);
    }

    @Override
    @PreAuthorize("""
                hasRole('certificate', 'upload') || hasRole('drawing', 'upload') || hasRole('document', 'upload')
                || hasRole('report', 'upload') || hasRole('invoice', 'upload') || hasRole('complaint', 'upload')
                || hasRole('image', 'upload') || hasRole('application-document', 'upload') || hasRole('registration-document', 'upload')
                || hasRole('audit-document', 'upload') || hasRole('audit-report', 'upload')
            """)
    public ResponseEntity<UploadFileRestDto> uploadFile(
            final UUID documentId,
            final MultipartFile file,
            final Boolean publishForBusinessPartner
                                                       ) {
        final long maxFileSize = 1024L * 1024;
        if (file == null || file.isEmpty() || file.getSize() > maxFileSize || file.getName().matches(File.DOCUMENT_NAME_REGEX)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        final UploadFileUseCase.Input input = inputMapper.toInput(documentId,
                                                                  file,
                                                                  authorizationService.getResourceAuthorizationInfoMap(UPLOAD_OPERATION),
                                                                  publishForBusinessPartner);
        final UploadFileUseCase.Output output = uploadFileUseCase.process(input);
        return ResponseEntity.ok(responseDtoMapper.toDto(output));
    }


}
