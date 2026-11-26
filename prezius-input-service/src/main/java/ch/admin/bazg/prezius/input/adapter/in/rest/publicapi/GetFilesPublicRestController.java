package ch.admin.bazg.prezius.input.adapter.in.rest.publicapi;

import ch.admin.bazg.prezius.input.application.ports.in.DownloadFileUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Tag(name = "PreziusInput get file public api", description = "The public api to get a file")
@RestController
@RequestMapping("/public-api/")
@RequiredArgsConstructor
class GetFilesPublicRestController {

    private final DownloadFileUseCase downloadFileUseCase;

    @GetMapping(value = "files/{fileId}")
    @PreAuthorize("""
                hasRole('certificate', 'read') || hasRole('drawing', 'read') || hasRole('document', 'read')
                || hasRole('report', 'read') || hasRole('invoice', 'read') || hasRole('complaint', 'read')
                || hasRole('image', 'read')
            """)
    public ResponseEntity<Resource> downloadFile(@PathVariable final UUID fileId) {
        final DownloadFileUseCase.Output output = downloadFileUseCase.process(fileId, Map.of(), true);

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
}
