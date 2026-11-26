package ch.admin.bazg.prezius.input.application.services;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.security.access.AccessDeniedException;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DocumentAccessibilityServiceTest {

    private final DocumentAccessibilityService serviceUnderTest = new DocumentAccessibilityService();
    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @ParameterizedTest(name = "When authorizationInfo.isAllowedToAccess returns {0} then throw exception: {1}")
    @MethodSource("provideArguments")
    void validatedAccessibility_whenReceiveDocument_thenValidateAccessibility(final boolean hasAccessReturn, final boolean expectedHasAccess) {
        final AuthorizationInfo mockAuthorizationInfo = Mockito.mock();
        when(mockAuthorizationInfo.isAllowedToAccess(any(), any(), any())).thenReturn(hasAccessReturn);
        final Document document = createDocument();

        if (expectedHasAccess) {
            assertDoesNotThrow(() -> serviceUnderTest.validatedAccessibility(document, mockAuthorizationInfo));
        } else {
            assertThrows(AccessDeniedException.class, () -> serviceUnderTest.validatedAccessibility(document, mockAuthorizationInfo));
        }
        verify(mockAuthorizationInfo).isAllowedToAccess(
                document.getControlOffice().getTenant(),
                document.getBusinessPartnerId(),
                document.getIntermediaryBusinessPartnerId());
    }

    @Test
    void validatedAccessibility_whenDocumentIsNull_thenValidateAccessibility(){
        final AuthorizationInfo mockAuthorizationInfo = Mockito.mock();
        when(mockAuthorizationInfo.isAllowedToAccess(any(), any(), any())).thenReturn(false);
        final Document document = null;

        assertThrows(AccessDeniedException.class, () -> serviceUnderTest.validatedAccessibility(document, mockAuthorizationInfo));
        verify(mockAuthorizationInfo).isAllowedToAccess(
                null,
                "",
                "");
    }

    @ParameterizedTest(name = "When authorizationInfo.isAllowedToAccess returns {0} then isAccessible returns: {1}")
    @MethodSource("provideArguments")
    void isAccessible_whenReceiveDocument_thenReturnAccessibility(final boolean hasAccessReturn, final boolean expectedIsAccessible) {
        final AuthorizationInfo mockAuthorizationInfo = Mockito.mock();
        when(mockAuthorizationInfo.isAllowedToAccess(any(), any(), any())).thenReturn(hasAccessReturn);
        final Document document = createDocument();

        final boolean result = serviceUnderTest.isAccessible(document, mockAuthorizationInfo);

        assertThat(result).isEqualTo(expectedIsAccessible);
        verify(mockAuthorizationInfo).isAllowedToAccess(
                document.getControlOffice().getTenant(),
                document.getBusinessPartnerId(),
                document.getIntermediaryBusinessPartnerId());
    }

    @Test
    void isAccessible_whenDocumentIsNull_thenReturnFalse() {
        final AuthorizationInfo mockAuthorizationInfo = Mockito.mock();
        when(mockAuthorizationInfo.isAllowedToAccess(any(), any(), any())).thenReturn(false);
        final Document document = null;

        final boolean result = serviceUnderTest.isAccessible(document, mockAuthorizationInfo);

        assertThat(result).isFalse();
        verify(mockAuthorizationInfo).isAllowedToAccess(null, "", "");
    }

    private static Stream<Arguments> provideArguments() {
        final boolean hasAccessReturnsTrue = true;
        final boolean hasAccessReturnsFalse = false;
        final boolean expectValid = true;
        final boolean expectNotValid = false;
        return Stream.of(
                Arguments.of(hasAccessReturnsTrue, expectValid),
                Arguments.of(hasAccessReturnsFalse, expectNotValid));
    }

    private Document createDocument() {
        return this.documentGenerator.generate(d -> d
                .controlOffice(ControlOffice.BASC)
                .businessPartnerId("a")
                .intermediaryBusinessPartnerId("b")
        );
    }
}
