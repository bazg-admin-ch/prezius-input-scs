package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.AddDocumentsForExistingContextUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.exception.DocumentContextNotFoundException;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class AddDocumentsForExistingContextHandlerIT extends ITBase {

    private static final String BUSINESS_PARTNER_ID = "12345";

    @Autowired
    private AddDocumentsForExistingContextHandler handlerUnderTest;

    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Test
    void givenExistingCollectiveApplicationContext_whenAddPhysicalMarkImage_thenPreserveDocumentsAndReuseContext() {
        final var applicationId = UUID.randomUUID().toString();
        final var existingDocuments = List.of(
                Document.createNew(applicationId, BUSINESS_PARTNER_ID, null, ControlOffice.ZEMK,
                        DocumentType.EXTRACT_OF_COMMERCIAL_REGISTER, DocumentSource.REGISTRATION_APPLICATION),
                Document.createNew(applicationId, BUSINESS_PARTNER_ID, null, ControlOffice.ZEMK,
                        DocumentType.MARK_IMAGE, DocumentSource.REGISTRATION_APPLICATION)
        );
        existingDocuments.forEach(storageHelper::store);
        final var originalDocumentIds = documentRepository.findAll().stream().map(Document::getId).toList();

        handlerUnderTest.process(new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION, applicationId, ControlOffice.ZEMK, BUSINESS_PARTNER_ID, null,
                Set.of(DocumentType.PHYSICAL_MARK_IMAGE)));

        final var savedDocuments = documentRepository.findAll();
        assertThat(savedDocuments)
                .extracting(Document::getDocType)
                .containsExactlyInAnyOrder(DocumentType.EXTRACT_OF_COMMERCIAL_REGISTER, DocumentType.MARK_IMAGE, DocumentType.PHYSICAL_MARK_IMAGE);
        assertThat(savedDocuments).extracting(Document::getId).containsAll(originalDocumentIds);
        assertThat(savedDocuments).allSatisfy(document -> {
            assertThat(document.getCorrelationId()).isEqualTo(applicationId);
            assertThat(document.getBusinessPartnerId()).isEqualTo(BUSINESS_PARTNER_ID);
        });
        verify(processExternalDocumentsPort, never()).createContext(any(), any(), any());
        verify(processExternalDocumentsPort).createDocument(argThat(document ->
                document.getDocType() == DocumentType.PHYSICAL_MARK_IMAGE && applicationId.equals(document.getCorrelationId())));
        verifyNoMoreInteractions(processExternalDocumentsPort);
    }

    @Test
    void whenValidInput_thenCreateAndStoreDocuments() {
        final var correlationId = UUID.randomUUID().toString();
        final var businessPartnerId = "12345";

        final var input = new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION,
                correlationId,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                Set.of(DocumentType.IMAGE, DocumentType.ADDITIONAL_DOCUMENT)
        );

        handlerUnderTest.process(input);
        verify(processExternalDocumentsPort, times(2)).createDocument(any());

        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .hasSize(2)
                .allSatisfy(document -> {
                    assertThat(document.getCorrelationId()).isEqualTo(correlationId);
                    assertThat(document.getBusinessPartnerId()).isEqualTo(businessPartnerId);
                    assertThat(document.getIntermediaryBusinessPartnerId()).isNull();
                    assertThat(document.getControlOffice()).isEqualTo(ControlOffice.ZEMK);
                    assertThat(document.getDocType()).isIn(DocumentType.IMAGE, DocumentType.ADDITIONAL_DOCUMENT);
                    assertThat(document.getDocumentSource()).isEqualTo(DocumentSource.REGISTRATION_APPLICATION);
                    assertThat(document.isLocked()).isFalse();
                });
    }

    @Test
    void whenBusinessPartnerIdNull_thenUsesNone() {
        final var correlationId = UUID.randomUUID().toString();

        final var input = new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION,
                correlationId,
                ControlOffice.ZEMK,
                null,
                null,
                Set.of(DocumentType.IMAGE)
        );

        handlerUnderTest.process(input);

        verify(processExternalDocumentsPort, times(1)).createDocument(any());

        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .hasSize(1)
                .allSatisfy(document -> {
                    assertThat(document.getCorrelationId()).isEqualTo(correlationId);
                    assertThat(document.getBusinessPartnerId()).isEqualTo("none");
                    assertThat(document.getIntermediaryBusinessPartnerId()).isNull();
                    assertThat(document.getControlOffice()).isEqualTo(ControlOffice.ZEMK);
                    assertThat(document.getDocType()).isEqualTo(DocumentType.IMAGE);
                    assertThat(document.getDocumentSource()).isEqualTo(DocumentSource.REGISTRATION_APPLICATION);
                });
    }

    @Test
    void whenAllDocumentTypesFilteredOut_thenNothingIsCreated() {
        final var correlationId = UUID.randomUUID().toString();

        final var input = new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION,
                correlationId,
                ControlOffice.ZEMK,
                "12345",
                null,
                Set.of(DocumentType.INVOICE)
        );

        handlerUnderTest.process(input);

        verify(processExternalDocumentsPort, never()).createDocument(any());
        assertThat(documentRepository.findAll()).isEmpty();
    }

    @Test
    void givenAuditCaseWithoutContext_whenAddDocuments_thenThrowNonPermanentExceptionAndCreateNothing() {
        final var auditCaseId = UUID.randomUUID().toString();

        assertThatThrownBy(() -> handlerUnderTest.process(new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.AUDIT_CASE, auditCaseId, ControlOffice.ZEMK, BUSINESS_PARTNER_ID, null,
                Set.of(DocumentType.AUDIT_REPORT))))
                .isInstanceOf(DocumentContextNotFoundException.class)
                .isNotInstanceOf(PreziusNotFoundException.class);

        assertThat(documentRepository.findAll()).isEmpty();
        verifyNoInteractions(processExternalDocumentsPort);
    }

    @Test
    void givenAuditCaseWithContext_whenAddAuditReport_thenDocumentIsCreated() {
        final var auditCaseId = UUID.randomUUID().toString();
        storageHelper.store(Document.createNew(auditCaseId, BUSINESS_PARTNER_ID, null, ControlOffice.ZEMK,
                DocumentType.AUDIT_PROOF, DocumentSource.AUDIT_CASE));

        handlerUnderTest.process(new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.AUDIT_CASE, auditCaseId, ControlOffice.ZEMK, BUSINESS_PARTNER_ID, null,
                Set.of(DocumentType.AUDIT_REPORT)));

        assertThat(documentRepository.findAll()).extracting(Document::getDocType)
                .containsExactlyInAnyOrder(DocumentType.AUDIT_PROOF, DocumentType.AUDIT_REPORT);
    }
}
