package ch.admin.bazg.prezius.input.adapter.in.rest.publicapi;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.DownloadLastFileByDocumentUseCase;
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

@Tag(name = "PreziusInput get file public api", description = "The public api to get a file")
@RestController
@RequestMapping("/public-api/")
@RequiredArgsConstructor
class DownloadLastFilePublicRestController {

    private final DownloadLastFileByDocumentUseCase downloadLastFileByDocumentUseCase;

    @GetMapping(value = "documents/{correlationId}/{documentType}/files/last")
    @PreAuthorize("""
                hasRole('certificate', 'read') || hasRole('drawing', 'read') || hasRole('document', 'read')
                || hasRole('report', 'read') || hasRole('invoice', 'read') || hasRole('complaint', 'read')
                || hasRole('image', 'read') || hasRole('application-document', 'read')
            """)
    public ResponseEntity<Resource> downloadLastFile(
            @PathVariable final String correlationId,
            @PathVariable final DocumentType documentType) {

        final DownloadLastFileByDocumentUseCase.Output output = downloadLastFileByDocumentUseCase.download(correlationId, documentType);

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
