package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.api.ui.api.DocumentsApi;
import ch.admin.bazg.prezius.input.api.ui.model.GetDocumentResponseDto;
import ch.admin.bazg.prezius.input.api.ui.model.GetDocumentsResponseDto;
import ch.admin.bazg.prezius.input.application.ports.in.query.GetDocumentByTypeQuery;
import ch.admin.bazg.prezius.input.application.ports.in.query.GetDocumentsQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class DocumentUiRestController implements DocumentsApi {

    private final GetDocumentByTypeQuery getDocumentByTypeQuery;
    private final GetDocumentsQuery getDocumentsQuery;
    private final ResourceAuthorizationInfoMapService resourceAuthorizationService;
    private final GetDocumentByTypeResponseMapper responseMapper;
    private final PreziusAuthorizationService authorizationService;
    private static final String READ_OPERATION = "read";

    @Override
    @PreAuthorize("""
                hasRole('certificate', 'read') || hasRole('drawing', 'read') || hasRole('document', 'read')
                || hasRole('report', 'read') || hasRole('invoice', 'read') || hasRole('complaint', 'read')
                || hasRole('image', 'read') || hasRole('registration-document', 'read') || hasRole('audit-document', 'read')
                || hasRole('audit-report', 'read')
            """)
    public ResponseEntity<GetDocumentResponseDto> getDocument(
            final String correlationId,
            final String documentType
                                                             ) {
        final DocumentType docType = DocumentType.valueOf(documentType);
        final AuthorizationInfo authorizationInfo = authorizationService.generateAuthorizationInfo(
                docType.getRole(), READ_OPERATION);
        final var document = getDocumentByTypeQuery.get(correlationId, docType, authorizationInfo);
        return ResponseEntity.ok(responseMapper.toResponseDto(document));
    }

    @Override
    @PreAuthorize("""
                hasRole('certificate', 'read') || hasRole('drawing', 'read') || hasRole('document', 'read')
                || hasRole('report', 'read') || hasRole('invoice', 'read') || hasRole('complaint', 'read')
                || hasRole('image', 'read') || hasRole('application-document', 'read') || hasRole('registration-document', 'read')
                || hasRole('audit-document', 'read') || hasRole('audit-report', 'read')
            """)
    public ResponseEntity<GetDocumentsResponseDto> getDocuments(final String correlationId) {
        final var authorizationMap = resourceAuthorizationService.getResourceAuthorizationInfoMap("read");
        final var documents = getDocumentsQuery.get(correlationId, authorizationMap);
        return ResponseEntity.ok(responseMapper.toResponseDtos(documents));
    }
}
