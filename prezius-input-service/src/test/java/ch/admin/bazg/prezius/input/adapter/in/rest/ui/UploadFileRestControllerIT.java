package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.application.ports.in.UploadFileUseCase;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class UploadFileRestControllerIT extends ITBase {

    private static final String CERTIFICATE_RESOURCE = "certificate";
    private static final String DRAWING_RESOURCE = "drawing";
    private static final String DOCUMENT_RESOURCE = "document";
    private static final String INVOICE_RESOURCE = "invoice";
    private static final String REPORT_RESOURCE = "report";
    private static final String COMPLAINT_RESOURCE = "complaint";
    private static final String IMAGE_RESOURCE = "image";
    private static final String READ_OPERATION = "read";
    private static final String UPLOAD_OPERATION = "upload";
    private static final String APPLICATION_DOCUMENT_OPERATION = "application-document";
    private static final String REGISTRATION_DOCUMENT_RESOURCE = "registration-document";

    private static final String BASE_URL = "/ui-api/documents";
    private static final UUID DOCUMENT_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UploadFileUseCase uploadFileUseCase;

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideUploadArguments")
    void uploadFile_whenRequestIsOk_thenReturnOk(final JeapAuthenticationToken token, final boolean expectedIsAllowed, final String description) {
        final MockMultipartFile mockFile = new MockMultipartFile("file", "multipartfile.txt",
                                                                 "text/plain", "some xml".getBytes());

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(multipart(BASE_URL.concat("/{documentId}/files"), DOCUMENT_ID)
                                         .file(mockFile)
                                         .with(authentication(token))
                                         .contentType(MediaType.MULTIPART_FORM_DATA_VALUE))
                        .andExpect(expectedIsAllowed ? status().isOk() : status().isForbidden())
                        .andReturn().getResponse();
        });

        if (expectedIsAllowed) {
            final var inputArgumentCaptor = ArgumentCaptor.forClass(UploadFileUseCase.Input.class);
            verify(this.uploadFileUseCase).process(inputArgumentCaptor.capture());

            assertThat(inputArgumentCaptor.getValue().documentId()).isEqualTo(DOCUMENT_ID);
            assertThat(inputArgumentCaptor.getValue().fileName()).isEqualTo(mockFile.getOriginalFilename());
            assertThat(inputArgumentCaptor.getValue().publishForBusinessPartner()).isFalse();
        } else {verify(this.uploadFileUseCase, never()).process(any());}
    }

    @Test
    void uploadFile_whenPublishForBusinessPartnerIsTrue_thenPassFlagToUseCase() throws Exception {
        final MockMultipartFile mockFile = new MockMultipartFile("file", "multipartfile.txt",
                                                                 "text/plain", "some xml".getBytes());
        final JeapAuthenticationToken token = createAuthenticationForUserRoles(
                createUserRole(CERTIFICATE_RESOURCE, UPLOAD_OPERATION)
                                                                                );

        this.mockMvc.perform(multipart(BASE_URL.concat("/{documentId}/files"), DOCUMENT_ID)
                                     .file(mockFile)
                                     .param("publishForBusinessPartner", "true")
                                     .with(authentication(token))
                                     .contentType(MediaType.MULTIPART_FORM_DATA_VALUE))
                    .andExpect(status().isOk());

        final var inputArgumentCaptor = ArgumentCaptor.forClass(UploadFileUseCase.Input.class);
        verify(this.uploadFileUseCase).process(inputArgumentCaptor.capture());
        assertTrue(inputArgumentCaptor.getValue().publishForBusinessPartner());
    }

    private static Stream<Arguments> provideUploadArguments() {
        return provideArguments();
    }

    private static Stream<Arguments> provideArguments() {
        return Stream.of(
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "certificate_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(CERTIFICATE_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "certificate_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "drawing_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DRAWING_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "drawing_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "document_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(DOCUMENT_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "document_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "complaint_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(COMPLAINT_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "complaint_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "image_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(IMAGE_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "image_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "report_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REPORT_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "report_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "invoice_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(INVOICE_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_OPERATION, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "invoice_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(APPLICATION_DOCUMENT_OPERATION, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "invoice_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REGISTRATION_DOCUMENT_RESOURCE, UploadFileRestControllerIT.UPLOAD_OPERATION)),
                             true, "registration-document_%s is allowed".formatted(UploadFileRestControllerIT.UPLOAD_OPERATION)),
                Arguments.of(createAuthenticationForUserRoles(createUserRole(REGISTRATION_DOCUMENT_RESOURCE, UploadFileRestControllerIT.READ_OPERATION)),
                             false, "registration-document_%s is forbidden".formatted(UploadFileRestControllerIT.READ_OPERATION))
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
