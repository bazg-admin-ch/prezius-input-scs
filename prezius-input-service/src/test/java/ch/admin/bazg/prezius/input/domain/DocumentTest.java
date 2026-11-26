package ch.admin.bazg.prezius.input.domain;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTest {

    @Test
    void createNew_whenCalled_thenCreateNewDocument() {
        final Document document = Document.createNew(
                "corrId", "12", "34",
                ControlOffice.BIEC,
                DocumentType.INVOICE,
                DocumentSource.INVOICE);

        assertThat(document.getId()).isNotNull();
        assertThat(document.getDocType()).isEqualTo(DocumentType.INVOICE);
        assertThat(document.getDocumentSource()).isEqualTo(DocumentSource.INVOICE);
        assertThat(document.getControlOffice()).isEqualTo(ControlOffice.BIEC);
        assertThat(document.getBusinessPartnerId()).isEqualTo("12");
        assertThat(document.getIntermediaryBusinessPartnerId()).isEqualTo("34");
        assertThat(document.getCorrelationId()).isEqualTo("corrId");
        assertThat(document.getFiles()).isEmpty();
        assertThat(document.isLocked()).isFalse();
    }

    @Test
    void lock_whenCalled_thenDocumentIsLocked() {
        final Document document = Document.createNew(
                "corrId", "12", "34",
                ControlOffice.BIEC,
                DocumentType.INVOICE,
                DocumentSource.INVOICE);

        assertThat(document.isLocked()).isFalse();

        document.lock();

        assertThat(document.isLocked()).isTrue();
    }

    @Test
    void unlock_whenCalled_thenDocumentIsUnlocked() {
        final Document document = Document.createNew(
                "corrId", "12", "34",
                ControlOffice.BIEC,
                DocumentType.INVOICE,
                DocumentSource.INVOICE);

        document.lock();
        assertThat(document.isLocked()).isTrue();

        document.unlock();

        assertThat(document.isLocked()).isFalse();
    }

}