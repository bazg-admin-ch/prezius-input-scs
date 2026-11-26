package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.testenvironment.PostgreSqlITBase;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class CreateContextAndDocumentsHandlerIT extends PostgreSqlITBase {

    private final CreateContextAndDocumentsHandler handlerUnderTest;

    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Test
    void whenValidInputWithoutIntermediaryBusinessPartnerAndDocTypeHallmarkingPosition_thenCreateContextAndDocumentsWithCorrectCodes() {
        final var hallmarkingPositionSource = DocumentSource.HALLMARKING_POSITION;
        final var correlationId = UUID.randomUUID().toString();
        final var businessPartnerId = "12345";
        final var controlOfficeId = ControlOffice.BIEC;
        final var input = new CreateContextAndDocumentsUseCase.Input(
                hallmarkingPositionSource,
                correlationId,
                controlOfficeId,
                businessPartnerId,
                null,
                null
        );
        final var expectedDocumentSize = 6;

        handlerUnderTest.process(input);

        verify(processExternalDocumentsPort).createContext(hallmarkingPositionSource.getContextTypeId(), correlationId, businessPartnerId);
        verify(processExternalDocumentsPort, times(expectedDocumentSize)).createDocument(any());
        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .hasSize(expectedDocumentSize)
                .allSatisfy(document -> {
                    assertThat(document.getDocType()).isIn(
                            DocumentType.CERTIFICATE_REPORT,  DocumentType.COMPLAINT_PROTOCOL,
                            DocumentType.IMAGE, DocumentType.MATERIAL_CERTIFICATE,
                            DocumentType.DRAWING, DocumentType.ADDITIONAL_DOCUMENT);
                    assertThat(document.getBusinessPartnerId()).isEqualTo(businessPartnerId);
                    assertThat(document.getIntermediaryBusinessPartnerId()).isNull();
                    assertThat(document.getControlOffice()).isEqualTo(controlOfficeId);
                    assertThat(document.getCorrelationId()).isEqualTo(correlationId);
                });
    }

    @Test
    void whenDocumentSourceInvoiceAndTenantBazg_thenCreateContextAndDocumentsWithCorrectCodes() {
        final var hallmarkingPositionSource = DocumentSource.INVOICE;
        final var correlationId = UUID.randomUUID().toString();
        final var businessPartnerId = "12345";
        final var controlOfficeId = ControlOffice.BIEC;
        final var input = new CreateContextAndDocumentsUseCase.Input(
                hallmarkingPositionSource,
                correlationId,
                controlOfficeId,
                businessPartnerId,
                null,
                null
        );
        final var expectedDocumentSize = 1;

        handlerUnderTest.process(input);

        verify(processExternalDocumentsPort).createContext(hallmarkingPositionSource.getContextTypeId(), correlationId, businessPartnerId);
        verify(processExternalDocumentsPort, times(expectedDocumentSize)).createDocument(any());
        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .hasSize(expectedDocumentSize)
                .allSatisfy(document -> {
                    assertThat(document.getDocType()).isEqualTo(DocumentType.ADDITIONAL_INVOICE_DOCUMENTS);
                    assertThat(document.getBusinessPartnerId()).isEqualTo(businessPartnerId);
                    assertThat(document.getControlOffice()).isEqualTo(controlOfficeId);
                    assertThat(document.getCorrelationId()).isEqualTo(correlationId);
                });
    }

    @Test
    void whenValidInputWithDocTypeAnalysisSeriesAndWithoutBpsAndControlOffice_thenCreateContextAndDocumentsWithCorrectCodes() {
        final var hallmarkingPositionSource = DocumentSource.ANALYSIS_SERIES;
        final var correlationId = UUID.randomUUID().toString();
        final var input = new CreateContextAndDocumentsUseCase.Input(
                hallmarkingPositionSource,
                correlationId,
                ControlOffice.ZEMK,
                null,
                null,
                null
        );
        final var expectedDocumentSize = 1;

        handlerUnderTest.process(input);

        verify(processExternalDocumentsPort).createContext(hallmarkingPositionSource.getContextTypeId(), correlationId, "none");
        verify(processExternalDocumentsPort, times(expectedDocumentSize)).createDocument(any());
        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .hasSize(expectedDocumentSize)
                .allSatisfy(document -> {
                    assertThat(document.getDocType().getBazgCode()).isEqualTo("ANPBB");
                    assertThat(document.getDocType()).isEqualTo(DocumentType.ANALYSIS_PROTOCOL);
                    assertThat(document.getBusinessPartnerId()).isEqualTo("none");
                    assertThat(document.getIntermediaryBusinessPartnerId()).isNull();
                    assertThat(document.getControlOffice()).isEqualTo(ControlOffice.ZEMK);
        });
    }

    @Test
    void whenDocumentsAreCreated_thenLockedIsSetToFalse() {
        final var documentSource = DocumentSource.HALLMARKING_POSITION;
        final var correlationId = UUID.randomUUID().toString();
        final var businessPartnerId = "12345";
        final var controlOfficeId = ControlOffice.BIEC;
        final var input = new CreateContextAndDocumentsUseCase.Input(
                documentSource,
                correlationId,
                controlOfficeId,
                businessPartnerId,
                null,
                null
        );

        handlerUnderTest.process(input);

        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .isNotEmpty()
                .allSatisfy(document -> assertThat(document.isLocked()).isFalse());
    }

    @Test
    void whenExplicitDocumentTypesProvided_thenOnlyThoseDocumentTypesAreCreated() {
        final var documentSource = DocumentSource.HALLMARKING_POSITION;
        final var correlationId = UUID.randomUUID().toString();
        final var businessPartnerId = "12345";
        final var controlOfficeId = ControlOffice.BIEC;
        final var explicitDocumentTypes = Set.of(
                DocumentType.IMAGE,
                DocumentType.ADDITIONAL_DOCUMENT
        );
        final var input = new CreateContextAndDocumentsUseCase.Input(
                documentSource,
                correlationId,
                controlOfficeId,
                businessPartnerId,
                null,
                explicitDocumentTypes
        );
        final var expectedDocumentSize = 2;

        handlerUnderTest.process(input);

        verify(processExternalDocumentsPort).createContext(documentSource.getContextTypeId(), correlationId, businessPartnerId);
        verify(processExternalDocumentsPort, times(expectedDocumentSize)).createDocument(any());
        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .hasSize(expectedDocumentSize)
                .allSatisfy(document -> {
                    assertThat(document.getDocType()).isIn(DocumentType.IMAGE, DocumentType.ADDITIONAL_DOCUMENT);
                    assertThat(document.getBusinessPartnerId()).isEqualTo(businessPartnerId);
                    assertThat(document.getControlOffice()).isEqualTo(controlOfficeId);
                    assertThat(document.getCorrelationId()).isEqualTo(correlationId);
                    assertThat(document.getDocumentSource()).isEqualTo(documentSource);
                });
    }

    @Test
    void whenDocumentSourceRegistrationWithExplicitDocumentType_thenCreateContextAndDocumentWithCorrectSource() {
        final var documentSource = DocumentSource.REGISTRATION;
        final var correlationId = UUID.randomUUID().toString();
        final var businessPartnerId = "12345";
        final var controlOfficeId = ControlOffice.ZEMK;
        final var explicitDocumentTypes = Set.of(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS);
        final var input = new CreateContextAndDocumentsUseCase.Input(
                documentSource,
                correlationId,
                controlOfficeId,
                businessPartnerId,
                null,
                explicitDocumentTypes
        );

        handlerUnderTest.process(input);

        verify(processExternalDocumentsPort).createContext(documentSource.getContextTypeId(), correlationId, businessPartnerId);
        verify(processExternalDocumentsPort, times(1)).createDocument(any());
        final var foundDocuments = documentRepository.findAll();
        assertThat(foundDocuments)
                .hasSize(1)
                .allSatisfy(document -> {
                    assertThat(document.getDocType()).isEqualTo(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS);
                    assertThat(document.getDocumentSource()).isEqualTo(DocumentSource.REGISTRATION);
                    assertThat(document.getBusinessPartnerId()).isEqualTo(businessPartnerId);
                    assertThat(document.getControlOffice()).isEqualTo(controlOfficeId);
                    assertThat(document.getCorrelationId()).isEqualTo(correlationId);
                });
    }


    @Test
    void whenEmptyDocumentTypesProvided_thenNoContextAndNoDocumentsAreCreated() {
        handlerUnderTest.process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION, UUID.randomUUID().toString(), ControlOffice.ZEMK, "12345", null, Set.of()));

        verifyNoInteractions(processExternalDocumentsPort);
        assertThat(documentRepository.findAll()).isEmpty();
    }

    @ParameterizedTest(name = "when {1}")
    @MethodSource("invalidInputArguments")
    void whenInputIsInvalid_thenThrowConstraintViolationException(final CreateContextAndDocumentsUseCase.Input input, final String ignore) {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }

    private static Stream<Arguments> invalidInputArguments() {
        return Stream.of(
                Arguments.of(null, "input object is null"),
                Arguments.of(new CreateContextAndDocumentsUseCase.Input(
                        null, "corrId", ControlOffice.BIEC, "123", null, null
                             ), "documentSource is null"),
                Arguments.of(new CreateContextAndDocumentsUseCase.Input(
                        DocumentSource.ANALYSIS_ORDER, "corrId", null, "123", null, null
                ), "controlOffice is null"),
                Arguments.of(new CreateContextAndDocumentsUseCase.Input(
                        DocumentSource.ANALYSIS_ORDER, "", ControlOffice.BIEC, "123", null, null
                ), "correlationId is empty"),
                Arguments.of(new CreateContextAndDocumentsUseCase.Input(
                        DocumentSource.ANALYSIS_ORDER, null, ControlOffice.BIEC, "123", null, null
                ), "correlationId is null")
                        );
    }

}
