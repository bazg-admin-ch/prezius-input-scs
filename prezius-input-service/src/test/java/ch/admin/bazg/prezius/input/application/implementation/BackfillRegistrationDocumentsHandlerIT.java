package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Input;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.RegistrationInput;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Result;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Status;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.testenvironment.PostgreSqlITBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class BackfillRegistrationDocumentsHandlerIT extends PostgreSqlITBase {

    @Autowired
    private BackfillRegistrationDocumentsUseCase handlerUnderTest;
    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Test
    void whenDryRunWithExistingAndMissingDocuments_thenReportWithoutSideEffects() {
        final UUID existingId = UUID.randomUUID();
        final UUID missingId = UUID.randomUUID();
        final var existing = documentRepository.save(registrationDocument(existingId));

        final var results = handlerUnderTest.process(new Input(List.of(entry(existingId), entry(missingId)), true));

        assertThat(results).extracting(Result::status).containsExactly(Status.SKIPPED, Status.WOULD_CREATE);
        assertThat(documentRepository.findAll()).extracting(Document::getId).containsExactly(existing.getId());
        verifyNoInteractions(processExternalDocumentsPort);
    }

    @Test
    void whenRegistrationMissing_thenCreateWithItsPartnerAndRegistrationCodes() {
        final UUID registrationId = UUID.randomUUID();

        final var results = handlerUnderTest.process(new Input(List.of(entry(registrationId)), false));

        assertThat(results).containsExactly(new Result(registrationId, Status.CREATED, null));
        verify(processExternalDocumentsPort).createContext("PRDMP", registrationId.toString(), "partner-12345");
        verify(processExternalDocumentsPort).createDocument(argThat(document ->
                document.getDocType().getBazgCode().equals("MBAAB")
                        && document.getBusinessPartnerId().equals("partner-12345")));
        assertThat(documentRepository.findAll()).singleElement().satisfies(document -> {
            assertThat(document.getCorrelationId()).isEqualTo(registrationId.toString());
            assertThat(document.getDocType()).isEqualTo(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS);
            assertThat(document.getBusinessPartnerId()).isEqualTo("partner-12345");
            assertThat(document.getDocumentSource()).isEqualTo(DocumentSource.REGISTRATION);
            assertThat(document.getControlOffice()).isEqualTo(ControlOffice.ZEMK);
        });
    }

    @Test
    void whenLegacyRegistrationHasNoPartner_thenUseNoneFallback() {
        final UUID registrationId = UUID.randomUUID();

        final var results = handlerUnderTest.process(new Input(List.of(new RegistrationInput(registrationId, null)), false));

        assertThat(results).containsExactly(new Result(registrationId, Status.CREATED, null));
        verify(processExternalDocumentsPort).createContext("PRDMP", registrationId.toString(), "none");
        verify(processExternalDocumentsPort).createDocument(argThat(document -> document.getBusinessPartnerId().equals("none")));
        assertThat(documentRepository.findAll()).singleElement()
                .satisfies(document -> assertThat(document.getBusinessPartnerId()).isEqualTo("none"));
    }

    @Test
    void whenRegistrationAlreadyHasDocument_thenSkipWithoutCallingChartera() {
        final UUID registrationId = UUID.randomUUID();
        final var existing = documentRepository.save(registrationDocument(registrationId));

        final var results = handlerUnderTest.process(new Input(List.of(entry(registrationId)), false));

        assertThat(results).extracting(Result::status).containsExactly(Status.SKIPPED);
        assertThat(documentRepository.findAll()).extracting(Document::getId).containsExactly(existing.getId());
        verifyNoInteractions(processExternalDocumentsPort);
    }

    @Test
    void whenBatchRepeatsRegistration_thenCreateOnlyOnce() {
        final UUID registrationId = UUID.randomUUID();

        final var results = handlerUnderTest.process(new Input(List.of(entry(registrationId), entry(registrationId)), false));

        assertThat(results).extracting(Result::status).containsExactly(Status.CREATED, Status.SKIPPED);
        assertThat(documentRepository.count()).isEqualTo(1);
        verify(processExternalDocumentsPort).createContext("PRDMP", registrationId.toString(), "partner-12345");
        verify(processExternalDocumentsPort).createDocument(any());
        verifyNoMoreInteractions(processExternalDocumentsPort);
    }

    @Test
    void whenMiddleCharteraCallFails_thenKeepEarlierCommitAndContinueProcessing() {
        final UUID firstId = UUID.randomUUID();
        final UUID failedId = UUID.randomUUID();
        final UUID lastId = UUID.randomUUID();
        doThrow(new IllegalStateException("Chartera unavailable"))
                .when(processExternalDocumentsPort).createDocument(argThat(document ->
                        document.getCorrelationId().equals(failedId.toString())));

        final var results = handlerUnderTest.process(new Input(List.of(entry(firstId), entry(failedId), entry(lastId)), false));

        assertThat(results).extracting(Result::status).containsExactly(Status.CREATED, Status.FAILED, Status.CREATED);
        assertThat(results.get(1).reason()).contains("reconcile Chartera");
        assertThat(documentRepository.findAll()).extracting(Document::getCorrelationId)
                .containsExactlyInAnyOrder(firstId.toString(), lastId.toString());
        verify(processExternalDocumentsPort, times(3)).createDocument(any());
    }

    private static RegistrationInput entry(final UUID id) {
        return new RegistrationInput(id, "partner-12345");
    }

    private static Document registrationDocument(final UUID id) {
        return Document.createNew(id.toString(), "partner-12345", null, ControlOffice.ZEMK,
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS, DocumentSource.REGISTRATION);
    }
}
