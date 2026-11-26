package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.application.ports.in.DownloadFileUseCase;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetFileRestControllerIT extends ITBase {

    private static final String CERTIFICATE_RESOURCE = "certificate";
    private static final String DRAWING_RESOURCE = "drawing";
    private static final String DOCUMENT_RESOURCE = "document";
    private static final String INVOICE_RESOURCE = "invoice";
    private static final String REPORT_RESOURCE = "report";
    private static final String COMPLAINT_RESOURCE = "complaint";
    private static final String IMAGE_RESOURCE = "image";
    private static final String READ_OPERATION = "read";
    private static final String DELETE_OPERATION = "delete";
    private static final String APPLICATION_DOCUMENT_OPERATION = "application-document";
    private static final String REGISTRATION_DOCUMENT_RESOURCE = "registration-document";
    private static final String BASE_URL = "/ui-api/files/";
    private static final UUID FILE_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DownloadFileUseCase downloadFileUseCase;

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideReadArguments")
    void downloadFile_whenRequestIsOk_thenReturnOk(final JeapAuthenticationToken token, final boolean expectedIsAllowed, final String description) {
        mockUseCase(FILE_ID);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL.concat("{fileId}"), FILE_ID).with(authentication(token)))
                        .andExpect(expectedIsAllowed ? status().isOk() : status().isForbidden())
                        .andReturn().getResponse();
        });
        verify(this.downloadFileUseCase, times(expectedIsAllowed ? 1 : 0)).process(eq(FILE_ID), any(), eq(false));
    }

    private static Stream<Arguments> provideReadArguments() {
        return provideArguments();
    }

    private static Stream<Arguments> provideArguments() {
        return Stream.of(
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "certificate_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "certificate_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "drawing_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "drawing_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "document_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "document_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "complaint_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "complaint_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "image_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "image_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "report_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "report_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "invoice_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_OPERATION, GetFileRestControllerIT.READ_OPERATION)),
                             true, "invoice_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_OPERATION, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REGISTRATION_DOCUMENT_RESOURCE, GetFileRestControllerIT.READ_OPERATION)),
                             true, "registration-document_%s is allowed".formatted(GetFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REGISTRATION_DOCUMENT_RESOURCE, GetFileRestControllerIT.DELETE_OPERATION)),
                             false, "registration-document_%s is forbidden".formatted(GetFileRestControllerIT.DELETE_OPERATION))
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

    private void mockUseCase(final UUID fileId) {
        final var output = new DownloadFileUseCase.Output("application/pdf", "file.pdf", Base64.getEncoder().encodeToString(PdfFileSample.pdfContent));
        when(downloadFileUseCase.process(eq(fileId), any(), eq(false))).thenReturn(output);
    }

}