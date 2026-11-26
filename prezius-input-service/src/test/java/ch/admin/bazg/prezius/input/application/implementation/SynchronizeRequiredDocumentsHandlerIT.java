package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.SynchronizeRequiredDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.EXTRACT_OF_COMMERCIAL_REGISTER;
import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.MARK_IMAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class SynchronizeRequiredDocumentsHandlerIT extends ITBase {

    private static final String BUSINESS_PARTNER_ID = "12345";

    private final SynchronizeRequiredDocumentsUseCase handlerUnderTest;
    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Test
    void givenNoExistingDocuments_whenProcess_thenCreateContextWithRequiredDocuments() {
        final var correlationId = UUID.randomUUID().toString();

        handlerUnderTest.process(new SynchronizeRequiredDocumentsUseCase.Input(
                correlationId, BUSINESS_PARTNER_ID, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER, MARK_IMAGE)));

        verify(processExternalDocumentsPort).createContext(DocumentSource.REGISTRATION_APPLICATION.getContextTypeId(), correlationId, BUSINESS_PARTNER_ID);
        verify(processExternalDocumentsPort, times(2)).createDocument(any());
        assertThat(documentRepository.findAll())
                .extracting(Document::getDocType)
                .containsExactlyInAnyOrder(EXTRACT_OF_COMMERCIAL_REGISTER, MARK_IMAGE);
    }

    @Test
    void givenExistingContextAndNewRequiredDocumentType_whenProcess_thenAddDocumentToExistingContext() {
        final var correlationId = UUID.randomUUID().toString();
        givenExistingDocuments(correlationId, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER));

        handlerUnderTest.process(new SynchronizeRequiredDocumentsUseCase.Input(
                correlationId, BUSINESS_PARTNER_ID, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER, MARK_IMAGE)));

        verify(processExternalDocumentsPort, never()).createContext(any(), any(), any());
        verify(processExternalDocumentsPort).createDocument(any());
        assertThat(documentRepository.findAll())
                .extracting(Document::getDocType)
                .containsExactlyInAnyOrder(EXTRACT_OF_COMMERCIAL_REGISTER, MARK_IMAGE);
    }

    @Test
    void givenDocumentWithoutFilesNoLongerRequired_whenProcess_thenDeleteDocument() {
        final var correlationId = UUID.randomUUID().toString();
        givenExistingDocuments(correlationId, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER, MARK_IMAGE));

        handlerUnderTest.process(new SynchronizeRequiredDocumentsUseCase.Input(
                correlationId, BUSINESS_PARTNER_ID, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER)));

        verify(processExternalDocumentsPort).deleteDocument(any(), any(), any());
        assertThat(documentRepository.findAll())
                .extracting(Document::getDocType)
                .containsExactly(EXTRACT_OF_COMMERCIAL_REGISTER);
    }

    @Test
    void givenRequiredDocumentsUnchanged_whenProcess_thenNoDocumentIsChanged() {
        final var correlationId = UUID.randomUUID().toString();
        givenExistingDocuments(correlationId, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER));

        handlerUnderTest.process(new SynchronizeRequiredDocumentsUseCase.Input(
                correlationId, BUSINESS_PARTNER_ID, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER)));

        verify(processExternalDocumentsPort, never()).createContext(any(), any(), any());
        verify(processExternalDocumentsPort, never()).createDocument(any());
        verify(processExternalDocumentsPort, never()).deleteDocument(any(), any(), any());
        assertThat(documentRepository.findAll()).hasSize(1);
    }

    @Test
    void whenRequiredDocumentTypesEmpty_thenNoValidationError() {
        final var correlationId = UUID.randomUUID().toString();

        assertDoesNotThrow(() -> handlerUnderTest.process(new SynchronizeRequiredDocumentsUseCase.Input(
                correlationId, BUSINESS_PARTNER_ID, Set.of())));
    }

    @ParameterizedTest(name = "when {1}")
    @MethodSource("invalidInputArguments")
    void whenInputIsInvalid_thenThrowConstraintViolationException(final SynchronizeRequiredDocumentsUseCase.Input input, final String ignore) {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
        verify(processExternalDocumentsPort, never()).createContext(any(), any(), any());
        verify(processExternalDocumentsPort, never()).createDocument(any());
        verify(processExternalDocumentsPort, never()).deleteDocument(any(), any(), any());
    }

    private static Stream<Arguments> invalidInputArguments() {
        return Stream.of(
                Arguments.of(null, "input object is null"),
                Arguments.of(new SynchronizeRequiredDocumentsUseCase.Input(
                        null, BUSINESS_PARTNER_ID, Set.of(MARK_IMAGE)), "correlationId is null"),
                Arguments.of(new SynchronizeRequiredDocumentsUseCase.Input(
                        " ", BUSINESS_PARTNER_ID, Set.of(MARK_IMAGE)), "correlationId is blank"),
                Arguments.of(new SynchronizeRequiredDocumentsUseCase.Input(
                        UUID.randomUUID().toString(), null, Set.of(MARK_IMAGE)), "businessPartnerId is null"),
                Arguments.of(new SynchronizeRequiredDocumentsUseCase.Input(
                        UUID.randomUUID().toString(), " ", Set.of(MARK_IMAGE)), "businessPartnerId is blank"),
                Arguments.of(new SynchronizeRequiredDocumentsUseCase.Input(
                        UUID.randomUUID().toString(), BUSINESS_PARTNER_ID, null), "requiredDocumentTypes is null")
        );
    }

    private void givenExistingDocuments(final String correlationId, final Set<DocumentType> documentTypes) {
        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION, correlationId, ControlOffice.ZEMK, BUSINESS_PARTNER_ID, null, documentTypes));
        clearInvocations(processExternalDocumentsPort);
    }
}
