package ch.admin.bazg.prezius.input.adapter.in.rest.publicapi;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.DownloadLastFileByDocumentUseCase;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.testenvironment.generator.PdfFileSample;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class DownloadLastFilePublicRestControllerIT extends ITBase {

    private static final String CERTIFICATE_RESOURCE = "certificate";
    private static final String DRAWING_RESOURCE = "drawing";
    private static final String DOCUMENT_RESOURCE = "document";
    private static final String INVOICE_RESOURCE = "invoice";
    private static final String REPORT_RESOURCE = "report";
    private static final String COMPLAINT_RESOURCE = "complaint";
    private static final String IMAGE_RESOURCE = "image";
    private static final String APPLICATION_DOCUMENT_RESOURCE = "application-document";
    private static final String READ_OPERATION = "read";
    private static final String DELETE_OPERATION = "delete";
    private static final String BASE_URL = "/public-api/documents/{correlationId}/{documentType}/files/last";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DownloadLastFileByDocumentUseCase downloadLastFileByDocumentUseCase;

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideReadArguments")
    void whenDifferentRolesProvided_thenReturnOkOrForbidden(final JeapAuthenticationToken token, final boolean expectedIsAllowed, final String description) {
        final var correlationId = "corr_01";
        final var documentType = DocumentType.TEST_REPORT;
        final var contentType = MediaType.APPLICATION_JSON;
        final var fileBytes = PdfFileSample.pdfContent;

        final var output = new DownloadLastFileByDocumentUseCase.Output(contentType.toString(), "file.pdf", Base64.getEncoder().encodeToString(fileBytes));
        when(downloadLastFileByDocumentUseCase.download(any(), any())).thenReturn(output);

        assertDoesNotThrow(() -> {
            final var action = this.mockMvc.perform(get(BASE_URL, correlationId, documentType).with(authentication(token)));
            if (expectedIsAllowed) {
                action.andExpect(status().isOk())
                      .andExpect(content().contentType(contentType))
                      .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, HttpHeaders.CONTENT_DISPOSITION))
                      .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                                                 ContentDisposition.attachment().filename(output.fileName()).build().toString()))
                      .andExpect(content().bytes(fileBytes));
            } else {
                action.andExpect(status().isForbidden());
            }

            final var expectedUseCaseCallCount = expectedIsAllowed ? 1 : 0;
            verify(downloadLastFileByDocumentUseCase, times(expectedUseCaseCallCount)).download(correlationId, documentType);
        });
    }

    private static Stream<Arguments> provideReadArguments() {
        return Stream.of(
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, READ_OPERATION)),
                             true, "certificate_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, DELETE_OPERATION)),
                             false, "certificate_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, READ_OPERATION)),
                             true, "drawing_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, DELETE_OPERATION)),
                             false, "drawing_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, READ_OPERATION)),
                             true, "document_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, DELETE_OPERATION)),
                             false, "document_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, READ_OPERATION)),
                             true, "complaint_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, DELETE_OPERATION)),
                             false, "complaint_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, READ_OPERATION)),
                             true, "image_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, DELETE_OPERATION)),
                             false, "image_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, READ_OPERATION)),
                             true, "report_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, DELETE_OPERATION)),
                             false, "report_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, READ_OPERATION)),
                             true, "invoice_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, DELETE_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, READ_OPERATION)),
                             true, "invoice_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, DELETE_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_RESOURCE, READ_OPERATION)),
                             true, "application-document_%s is allowed".formatted(READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_RESOURCE, DELETE_OPERATION)),
                             false, "application-document_%s is forbidden".formatted(DELETE_OPERATION))
                        );
    }

    private static SemanticApplicationRole createUserRole(final String resource, final String operation) {
        return SemanticApplicationRole.builder()
                                      .system("prezius")
                                      .resource(resource)
                                      .operation(operation)
                                      .build();
    }

    private static JeapAuthenticationToken createAuthenticationForUserRoles(final SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }

}