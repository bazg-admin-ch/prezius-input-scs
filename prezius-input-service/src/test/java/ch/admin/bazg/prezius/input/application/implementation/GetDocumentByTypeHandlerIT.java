package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.input.domain.exception.DocumentNotFoundException;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetDocumentByTypeHandlerIT extends ITBase {

    private final GetDocumentByTypeHandler handlerUnderTest;

    @Test
    void whenDocumentExists_thenReturnDocument() {
        final var storedDocument = storageHelper.store(documentGenerator.generate(d -> d
                        .files(List.of(FileGenerator.generate()))));

        final var result = handlerUnderTest.get(storedDocument.getCorrelationId(), storedDocument.getDocType(), AuthorizationInfo.createCanAccessAll());

        assertThat(result.getId()).isEqualTo(storedDocument.getId());
        assertThat(result.getFiles()).hasSize(1);
        assertThat(result.getFiles().getFirst().getId()).isEqualTo(storedDocument.getFiles().getFirst().getId());
    }

    @Test
    void whenDocumentIsAccessedByWrongControlOffice_thenThrowException() {
        final var storedDocument = storageHelper.store(documentGenerator.generate(d -> d
                .controlOffice(ControlOffice.BASC)));
        final var authInfoNe = AuthorizationInfo.asTenant(Tenant.NE);
        final var docType = storedDocument.getDocType();
        final var correlationId = storedDocument.getCorrelationId();

        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.get(correlationId, docType, authInfoNe));
    }

    @Test
    void whenDocumentDoesNotExist_thenThrowException() {
        final var authInfo = AuthorizationInfo.createCanAccessAll();

        assertThrows(DocumentNotFoundException.class, () -> handlerUnderTest.get("corrId", DocumentType.INVOICE, authInfo));
    }

    @ParameterizedTest
    @MethodSource(value = "invalidInputArguments")
    void whenInputIsNotValid_thenThrowConstraintViolationException(
            final String correlationId, final DocumentType documentType, final AuthorizationInfo authorizationInfo) {

        assertThrows(ConstraintViolationException.class,
                     () -> handlerUnderTest.get(correlationId, documentType, authorizationInfo));

    }

    private static Stream<Arguments> invalidInputArguments() {
        final var authInfo = AuthorizationInfo.createCanAccessAll();
        return Stream.of(
                Arguments.of("", DocumentType.ADDITIONAL_DOCUMENT, authInfo, "correlationId is blank"),
                Arguments.of(null, DocumentType.ADDITIONAL_DOCUMENT, authInfo, "correlationId is null"),
                Arguments.of("corrId", null, authInfo, "documentType is null"),
                Arguments.of("corrId", DocumentType.ADDITIONAL_DOCUMENT, null, "authInfo is null")
                        );
    }

}