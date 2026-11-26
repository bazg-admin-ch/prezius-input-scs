package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreDocumentPort;
import ch.admin.bazg.prezius.input.domain.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LockDocumentsHandlerTest {

    @Mock
    private GetDocumentsPort getDocumentsPort;

    @Mock
    private StoreDocumentPort storeDocumentPort;

    @InjectMocks
    private LockDocumentsHandler handlerUnderTest;

    @Captor
    private ArgumentCaptor<List<Document>> documentsCaptor;

    @Test
    void process_whenDocumentsExist_shouldLockAllDocuments() {
        // Given
        final String correlationId = "test-correlation-id";
        final Document doc1 = Document.builder().locked(false).build();
        final Document doc2 = Document.builder().locked(false).build();
        final List<Document> documents = List.of(doc1, doc2);

        when(getDocumentsPort.getAllByCorrelationId(correlationId)).thenReturn(documents);

        // When
        handlerUnderTest.process(correlationId);

        // Then
        verify(storeDocumentPort).storeAll(documentsCaptor.capture());
        final List<Document> lockedDocuments = documentsCaptor.getValue();

        assertThat(lockedDocuments).hasSize(2).allMatch(Document::isLocked);
    }

    @Test
    void process_whenNoDocumentsExist_shouldNotCallStore() {
        // Given
        final String correlationId = "non-existent-correlation-id";
        when(getDocumentsPort.getAllByCorrelationId(correlationId)).thenReturn(new ArrayList<>());

        // When
        handlerUnderTest.process(correlationId);

        // Then
        verify(storeDocumentPort, never()).storeAll(any());
    }

    @Test
    void process_whenDocumentsAlreadyLocked_shouldStillProcessThem() {
        // Given
        final String correlationId = "test-correlation-id";
        final Document alreadyLockedDoc = Document.builder().locked(true).build();
        final List<Document> documents = List.of(alreadyLockedDoc);

        when(getDocumentsPort.getAllByCorrelationId(correlationId)).thenReturn(documents);

        // When
        handlerUnderTest.process(correlationId);

        // Then
        verify(storeDocumentPort).storeAll(documentsCaptor.capture());
        final List<Document> lockedDocuments = documentsCaptor.getValue();

        assertThat(lockedDocuments).hasSize(1);
        assertThat(lockedDocuments.get(0).isLocked()).isTrue();
    }
}
