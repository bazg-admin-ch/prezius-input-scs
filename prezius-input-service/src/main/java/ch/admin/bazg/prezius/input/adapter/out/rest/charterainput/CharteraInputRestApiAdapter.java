package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.UUID;

@Profile("!" + ProfileRegistry.CHARTERA_INPUT_MOCK)
@Component
@RequiredArgsConstructor
class CharteraInputRestApiAdapter implements ProcessExternalDocumentsPort {

    @Qualifier("charteraInputRestClient") final RestClient restClient;

    private static final String CONTEXT_ENDPOINT = "/api/v2/systems/{system-id}/contexts/{correlation-id}";
    private static final String FILE_ENDPOINT = "/api/v2/systems/{system-id}/contexts/{correlation-id}/documents/{document-id}/files/{file-id}";
    private static final String DOCUMENT_ENDPOINT = "/api/v2/systems/{system-id}/contexts/{correlation-id}/documents/{document-id}";
    private static final String BUSINESS_PARTNER_HEADER_NAME = "X-Bp-ID";

    @Override
    @Retryable
    public void createContext(final String contextTypeId, final String correlationId, final String businessPartnerId) {
        final var requestDto = new CreateContextRequestDto(contextTypeId, businessPartnerId);
        restClient
                .put()
                .uri(CONTEXT_ENDPOINT, PreziusSourceSystem.PREZIUS.getSystemId(), correlationId)
                .contentType(MediaType.APPLICATION_JSON)
                .header(BUSINESS_PARTNER_HEADER_NAME, businessPartnerId)
                .body(requestDto)
                .retrieve()
                .body(Void.class);
    }

    @Override
    @Retryable
    public void createDocument(final Document document) {
        final var tenant = document.getControlOffice().getTenant();
        final var docTypeCode = document.getDocType().getCodeByTenant(tenant);
        final var requestDto = new CreateDocumentRequestDto(docTypeCode, null);

        restClient
                .put()
                .uri(DOCUMENT_ENDPOINT,
                     PreziusSourceSystem.PREZIUS.getSystemId(),
                     document.getCorrelationId(),
                     document.getId())
                .header(BUSINESS_PARTNER_HEADER_NAME, document.getBusinessPartnerId())
                .body(requestDto)
                .retrieve()
                .body(Void.class);
    }

    @Override
    @Retryable
    public void uploadFile(final String correlationId, final UUID documentId, final UUID fileId, final String businessPartnerId,
                           final String base64Content, final String fileName) {
        restClient
                .put()
                .uri(FILE_ENDPOINT, PreziusSourceSystem.PREZIUS.getSystemId(), correlationId, documentId, fileId)
                .body(new CreateFileRequestDto(base64Content, fileName))
                .header(BUSINESS_PARTNER_HEADER_NAME, businessPartnerId)
                .retrieve()
                .body(Void.class);
    }

    @Override
    @Retryable
    public void deleteFile(final String correlationId, final UUID documentId, final UUID fileId, final String businessPartnerId) {
        restClient
                .delete()
                .uri(FILE_ENDPOINT, PreziusSourceSystem.PREZIUS.getSystemId(), correlationId, documentId, fileId)
                .header(BUSINESS_PARTNER_HEADER_NAME, businessPartnerId)
                .retrieve()
                .body(Void.class);
    }


    @Override
    @Retryable
    public void deleteDocument(final String correlationId, final UUID documentId, final String businessPartnerId) {
        restClient
                .delete()
                .uri(DOCUMENT_ENDPOINT, PreziusSourceSystem.PREZIUS.getSystemId(), correlationId, documentId)
                .header(BUSINESS_PARTNER_HEADER_NAME, businessPartnerId)
                .retrieve()
                .body(Void.class);
    }

    @Override
    @Retryable
    public void confirmContext(final String correlationId, final String businessPartnerId) {
        restClient
                .put()
                .uri(CONTEXT_ENDPOINT + "/status", PreziusSourceSystem.PREZIUS.getSystemId(), correlationId)
                .contentType(MediaType.APPLICATION_JSON)
                .header(BUSINESS_PARTNER_HEADER_NAME, businessPartnerId)
                .body("\"CONFIRMED\"")
                .retrieve()
                .body(Void.class);
    }

    @Override
    @Retryable
    public void deleteContext(final String correlationId, final String businessPartnerId) {
        restClient
                .delete()
                .uri(CONTEXT_ENDPOINT, PreziusSourceSystem.PREZIUS.getSystemId(), correlationId)
                .header(BUSINESS_PARTNER_HEADER_NAME, businessPartnerId)
                .retrieve()
                .body(Void.class);
    }

    @Override
    @Retryable
    public Optional<Output> downloadFile(final String correlationId, final UUID documentId, final UUID fileId, final String businessPartnerId) {
        final DownloadFileResponseDto downloadFileResponseDto =
            restClient
                .get()
                .uri(FILE_ENDPOINT, PreziusSourceSystem.PREZIUS.getSystemId(), correlationId, documentId, fileId)
                .header(BUSINESS_PARTNER_HEADER_NAME, businessPartnerId)
                .retrieve()
                .body(DownloadFileResponseDto.class);
        return Optional.ofNullable(downloadFileResponseDto)
                .map(dto -> new Output(downloadFileResponseDto.fileInfo().mimeType().mimeType(), downloadFileResponseDto.fileInfo().fileName(), downloadFileResponseDto.content()));
    }

    @Retryable
    public void registerDocType(final String docTypeId, final RegisterDocTypeRequestDto docTypeRegistrationDto) {
        restClient
                .put()
                .uri("/api/v2/systems/{system-id}/doc-types/{doc-type-id}", PreziusSourceSystem.PREZIUS.getSystemId(), docTypeId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(docTypeRegistrationDto)
                .retrieve()
                .body(Void.class);
    }

    @Retryable
    public void registerSystem(final RegisterSystemRequestDto registerSystemRequestDto) {
        restClient.put()
                  .uri("/api/v2/systems/{system-id}", PreziusSourceSystem.PREZIUS.getSystemId())
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(registerSystemRequestDto)
                  .retrieve()
                  .body(Void.class);
    }

    @Retryable
    public void registerContextType(final String contextTypeId, final RegisterContextTypeRequestDto registerContextTypeRequestDto) {
        restClient.put()
                  .uri("/api/v2/systems/{system-id}/context-types/{context-type-id}", PreziusSourceSystem.PREZIUS.getSystemId(), contextTypeId)
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(registerContextTypeRequestDto)
                  .retrieve()
                  .body(Void.class);
    }
}
