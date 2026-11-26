package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CharteraInputRestApiAdapterTest {

    @Test
    void downloadFile_whenResponseBodyPresent_thenMapsToOutput() {
        // Arrange
        final RestClient restClient = mock(RestClient.class);
        final RestClient.RequestHeadersUriSpec<?> requestHeadersUriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        final RestClient.RequestHeadersSpec<?> requestHeadersSpec = mock(RestClient.RequestHeadersSpec.class);
        final RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        final var adapter = new CharteraInputRestApiAdapter(restClient);

        final String correlationId = "corr-123";
        final UUID documentId = UUID.randomUUID();
        final UUID fileId = UUID.randomUUID();
        final String businessPartnerId = "bp-456";

        final String expectedMimeType = "application/pdf";
        final String expectedFileName = "test.pdf";
        final String expectedBase64Content = "VGhpcyBpcyBhIHRlc3QgZmlsZQ==";

        final var mimeTypeDto = DownloadFileResponseDto.MimeTypeDto.builder()
                                           .mimeId("PDF")
                                           .mimeType(expectedMimeType)
                                           .fileExtension("pdf")
                                           .build();
        final var apiDto = DownloadFileResponseDto.builder()
                                                  .fileInfo(DownloadFileResponseDto.DocumentFileDto.builder()
                                                                                   .fileId(fileId.toString())
                                                                                   .mimeType(mimeTypeDto)
                                                                                   .fileName(expectedFileName)
                                                                                   .build())
                                                  .content(expectedBase64Content)
                                                  .build();

        when(restClient.get()).thenReturn((RestClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object[].class))).thenReturn((RestClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.header("X-Bp-ID", businessPartnerId)).thenReturn((RestClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(DownloadFileResponseDto.class)).thenReturn(apiDto);

        // Act
        final var result = adapter.downloadFile(correlationId, documentId, fileId, businessPartnerId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().contentType()).isEqualTo(expectedMimeType);
        assertThat(result.get().fileName()).isEqualTo(expectedFileName);
        assertThat(result.get().fileContent()).isEqualTo(expectedBase64Content);
    }

    @Test
    void downloadFile_whenResponseBodyNull_thenReturnsEmptyOutput() {
        // Arrange
        final RestClient restClient = mock();
        @SuppressWarnings("unchecked")
        final RestClient.RequestHeadersUriSpec<?> requestHeadersUriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        @SuppressWarnings("unchecked")
        final RestClient.RequestHeadersSpec<?> requestHeadersSpec = mock(RestClient.RequestHeadersSpec.class);
        final RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        final var adapter = new CharteraInputRestApiAdapter(restClient);

        final String correlationId = "corr-123";
        final UUID documentId = UUID.randomUUID();
        final UUID fileId = UUID.randomUUID();
        final String businessPartnerId = "bp-456";

        when(restClient.get()).thenReturn((RestClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object[].class))).thenReturn((RestClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.header("X-Bp-ID", businessPartnerId)).thenReturn((RestClient.RequestHeadersSpec) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        // Simulate empty body -> block() yields null
        when(responseSpec.body(DownloadFileResponseDto.class)).thenReturn(null);

        // Act
        final var result = adapter.downloadFile(correlationId, documentId, fileId, businessPartnerId);

        // Assert
        assertThat(result).isEmpty();
    }
}
