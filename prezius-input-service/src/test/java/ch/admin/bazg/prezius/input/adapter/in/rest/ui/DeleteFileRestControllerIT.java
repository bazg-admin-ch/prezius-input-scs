package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.application.ports.in.DeleteFileUseCase;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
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

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class DeleteFileRestControllerIT extends ITBase {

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
    private DeleteFileUseCase deleteFileUseCase;

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideDeleteArguments")
    void uploadFile_whenRequestIsOk_thenReturnOk(final JeapAuthenticationToken token, final boolean expectedIsAllowed, final String description) {
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(delete(BASE_URL.concat("{fileId}"), FILE_ID)
                                         .with(authentication(token)))
                        .andExpect(expectedIsAllowed ? status().isOk() : status().isForbidden())
                        .andReturn().getResponse();
        });

        if (expectedIsAllowed) {
            verify(this.deleteFileUseCase).process(eq(FILE_ID), any());
        } else {
            verify(this.deleteFileUseCase, never()).process(any(), any());
        }
    }

    private static Stream<Arguments> provideDeleteArguments() {
        return provideArguments();
    }

    private static Stream<Arguments> provideArguments() {
        return Stream.of(
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "certificate_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "certificate_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "drawing_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "drawing_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "document_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "document_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "complaint_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "complaint_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "image_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "image_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "report_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "report_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "invoice_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_OPERATION, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "invoice_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_OPERATION, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REGISTRATION_DOCUMENT_RESOURCE, DeleteFileRestControllerIT.DELETE_OPERATION)),
                             true, "registration-document_%s is allowed".formatted(DeleteFileRestControllerIT.DELETE_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REGISTRATION_DOCUMENT_RESOURCE, DeleteFileRestControllerIT.READ_OPERATION)),
                             false, "registration-document_%s is forbidden".formatted(DeleteFileRestControllerIT.READ_OPERATION))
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
