package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.services.DocumentAccessibilityService;
import ch.admin.bazg.prezius.input.domain.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetDocumentsHandlerTest {

    @Mock
    private GetDocumentsPort getDocumentsPort;

    @Mock
    private DocumentAccessibilityService documentAccessibilityService;

    @InjectMocks
    private GetDocumentsHandler handlerUnderTest;

    @Test
    void get_whenDocumentsExist_shouldReturnAccessibleDocuments() {
        // Given
        final String correlationId = "test-correlation-id";
        final Document doc1 = Document.builder()
                                      .correlationId(correlationId)
                                      .docType(DocumentType.MATERIAL_CERTIFICATE)
                                      .build();
        final Document doc2 = Document.builder()
                                      .correlationId(correlationId)
                                      .docType(DocumentType.INVOICE)
                                      .build();
        final Document doc3 = Document.builder()
                                      .correlationId(correlationId)
                                      .docType(DocumentType.IMAGE)
                                      .build();
        final List<Document> documents = List.of(doc1, doc2, doc3);
        final Map<String, AuthorizationInfo> authorizationMap = Map.of();

        when(getDocumentsPort.getAllByCorrelationId(correlationId)).thenReturn(documents);
        when(documentAccessibilityService.isAccessible(eq(doc1), any())).thenReturn(true);
        when(documentAccessibilityService.isAccessible(eq(doc2), any())).thenReturn(false);
        when(documentAccessibilityService.isAccessible(eq(doc3), any())).thenReturn(true);

        // When
        final List<Document> result = handlerUnderTest.get(correlationId, authorizationMap);

        // Then
        verify(getDocumentsPort).getAllByCorrelationId(correlationId);
        assertThat(result).hasSize(2).containsExactly(doc1, doc3);
    }

    @Test
    void get_whenNoDocumentsExist_shouldReturnEmptyList() {
        // Given
        final String correlationId = "non-existent-correlation-id";
        final Map<String, AuthorizationInfo> authorizationMap = Map.of();
        when(getDocumentsPort.getAllByCorrelationId(correlationId)).thenReturn(List.of());

        // When
        final List<Document> result = handlerUnderTest.get(correlationId, authorizationMap);

        // Then
        verify(getDocumentsPort).getAllByCorrelationId(correlationId);
        assertThat(result).isEmpty();
    }

    @Test
    void get_whenAllDocumentsNotAccessible_shouldReturnEmptyList() {
        // Given
        final String correlationId = "test-correlation-id";
        final Document doc1 = Document.builder()
                                      .correlationId(correlationId)
                                      .docType(DocumentType.MATERIAL_CERTIFICATE)
                                      .build();
        final Document doc2 = Document.builder()
                                      .correlationId(correlationId)
                                      .docType(DocumentType.INVOICE)
                                      .build();
        final List<Document> documents = List.of(doc1, doc2);
        final Map<String, AuthorizationInfo> authorizationMap = Map.of();

        when(getDocumentsPort.getAllByCorrelationId(correlationId)).thenReturn(documents);
        when(documentAccessibilityService.isAccessible(any(), any())).thenReturn(false);

        // When
        final List<Document> result = handlerUnderTest.get(correlationId, authorizationMap);

        // Then
        verify(getDocumentsPort).getAllByCorrelationId(correlationId);
        assertThat(result).isEmpty();
    }
}
