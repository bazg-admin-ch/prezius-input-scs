package ch.admin.bazg.prezius.input.adapter.in.rest.publicapi;

import ch.admin.bazg.prezius.input.application.ports.in.query.GetFilesCountQuery;
import ch.admin.bazg.prezius.input.domain.PreziusDocumentGroup;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "PreziusInput get file count public api", description = "The public api to get the file count")
@RestController
@RequestMapping("/public-api/")
@RequiredArgsConstructor
class GetFilesCountPublicRestController {

    private final GetFilesCountQuery getFilesCountQuery;

    @GetMapping(value = "resources/{correlationId}/files/count", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("""
                hasRole('certificate', 'read') || hasRole('drawing', 'read') || hasRole('document', 'read')
                || hasRole('report', 'read') || hasRole('invoice', 'read') || hasRole('complaint', 'read')
                || hasRole('image', 'read')
            """)
    public ResponseEntity<FileCountResponseDto> getFileCount(@PathVariable final String correlationId,
                                                             @RequestParam final PreziusDocumentGroup documentGroup) {
        final int fileCount = this.getFilesCountQuery.getByCorrelationId(correlationId, documentGroup.getDocumentTypes());
        return ResponseEntity.ok(new FileCountResponseDto(fileCount));
    }
}
