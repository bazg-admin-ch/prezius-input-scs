package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.query.GetDocumentByTypeQuery;
import ch.admin.bazg.prezius.input.application.ports.in.query.GetDocumentsQuery;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetDocumentByTypeUiRestControllerIT extends ITBase {

    private static final String API_PATH = "/ui-api/documents";
    private static final String API_PATH_DOCUMENTS = "/ui-api/document-data";
    private static final SemanticApplicationRole INPUT_READ_ROLE = SemanticApplicationRole
            .builder()
            .system("prezius")
            .tenant(null)
            .resource("certificate")
            .operation("read")
            .build();

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GetDocumentByTypeQuery getDocumentByTypeQuery;
    @MockitoBean
    private GetDocumentsQuery getDocumentsQuery;

    @Test
    void whenCorrectRole_thenReturn200() {
        final var businessPartnerId = "BP_1234";
        final String expectedResponseBody = TestFileUtils.readResponseString("get_document_by_type_response.json");
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(businessPartnerId, INPUT_READ_ROLE)
                .build();

        final var correlationId = "c5d741a5-3649-4a5e-a542-665b27ef9bc6";
        final var documentType = DocumentType.MATERIAL_CERTIFICATE;
        final var file = FileGenerator.generate(f -> f.fileName("file.pdf").fileSize(4L));
        final var document = documentGenerator.generate(
                d -> d
                        .correlationId(correlationId)
                        .docType(documentType)
                        .files(List.of(file))
                                                       );
        ReflectionTestUtils.setField(document, "id", UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"));
        ReflectionTestUtils.setField(file, "id", UUID.fromString("441877c9-9853-446a-a1f1-48e1e8f331d7"));

        when(getDocumentByTypeQuery.get(anyString(), any(), any())).thenReturn(document);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH).accept(MediaType.APPLICATION_JSON)
                                              .param("correlationId", correlationId)
                                              .param("documentType", documentType.name())
                                              .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
            verify(getDocumentByTypeQuery).get(correlationId, documentType, AuthorizationInfo.asBusinessPartner(businessPartnerId));
        });
    }

    @Test
    void whenUserHasWrongRole_thenReturn403() {
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(SemanticApplicationRole.builder()
                                                      .system("prezius")
                                                      .resource("document")
                                                      .operation("test")
                                                      .build())
                .build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH).accept(MediaType.APPLICATION_JSON)
                                              .with(authentication(jeapAuthenticationToken))
                                              .param("correlationId", "123")
                                              .param("documentType", DocumentType.MATERIAL_CERTIFICATE.name())
                                )
                        .andExpect(status().isForbidden());

            verify(getDocumentByTypeQuery, never()).get(any(), any(), any());
        });
    }

    @Test
    void whenCorrectRole_registrationDocument_thenReturn200() {
        final String expectedResponseBody = TestFileUtils.readResponseString("get_document_by_type_response.json");
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(SemanticApplicationRole.builder()
                                                      .system("prezius")
                                                      .resource("registration-document")
                                                      .operation("read")
                                                      .build())
                .build();

        final var correlationId = "c5d741a5-3649-4a5e-a542-665b27ef9bc6";
        final var documentType = DocumentType.MATERIAL_CERTIFICATE;
        final var file = FileGenerator.generate(f -> f.fileName("file.pdf").fileSize(4L));
        final var document = documentGenerator.generate(
                d -> d
                        .correlationId(correlationId)
                        .docType(documentType)
                        .files(List.of(file))
                                                       );
        ReflectionTestUtils.setField(document, "id", UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"));
        ReflectionTestUtils.setField(file, "id", UUID.fromString("441877c9-9853-446a-a1f1-48e1e8f331d7"));

        when(getDocumentByTypeQuery.get(anyString(), any(), any())).thenReturn(document);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH).accept(MediaType.APPLICATION_JSON)
                                              .param("correlationId", correlationId)
                                              .param("documentType", documentType.name())
                                              .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });
    }

    @Test
    void whenDocumentIsLocked_thenReturnLockedFieldAsTrue() {
        final var businessPartnerId = "BP_1234";
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(businessPartnerId, INPUT_READ_ROLE)
                .build();

        final var correlationId = "c5d741a5-3649-4a5e-a542-665b27ef9bc6";
        final var documentType = DocumentType.MATERIAL_CERTIFICATE;
        final var file = FileGenerator.generate(f -> f.fileName("file.pdf").fileSize(4L));
        final var lockedDocument = documentGenerator.generate(
                d -> d
                        .correlationId(correlationId)
                        .docType(documentType)
                        .locked(true)
                        .files(List.of(file))
                                                             );
        ReflectionTestUtils.setField(lockedDocument, "id", UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"));
        ReflectionTestUtils.setField(file, "id", UUID.fromString("441877c9-9853-446a-a1f1-48e1e8f331d7"));

        when(getDocumentByTypeQuery.get(anyString(), any(), any())).thenReturn(lockedDocument);

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH).accept(MediaType.APPLICATION_JSON)
                                              .param("correlationId", correlationId)
                                              .param("documentType", documentType.name())
                                              .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(content().json("{\"locked\":true}"));
            verify(getDocumentByTypeQuery).get(correlationId, documentType, AuthorizationInfo.asBusinessPartner(businessPartnerId));
        });
    }

    @Test
    void getDocuments_whenCorrectRole_thenReturn200() {
        final var businessPartnerId = "BP_1234";
        final String expectedResponseBody = TestFileUtils.readResponseString("get_documents_response.json");
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(businessPartnerId, INPUT_READ_ROLE)
                .build();

        final var correlationId = "c5d741a5-3649-4a5e-a542-665b27ef9bc6";
        final var file1 = FileGenerator.generate(f -> f.fileName("file1.pdf").fileSize(4L));
        final var file2 = FileGenerator.generate(f -> f.fileName("file2.pdf").fileSize(8L));
        final var document1 = documentGenerator.generate(
                d -> d
                        .correlationId(correlationId)
                        .docType(DocumentType.MATERIAL_CERTIFICATE)
                        .files(List.of(file1))
                                                        );
        final var document2 = documentGenerator.generate(
                d -> d
                        .correlationId(correlationId)
                        .docType(DocumentType.INVOICE)
                        .files(List.of(file2))
                                                        );
        ReflectionTestUtils.setField(document1, "id", UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"));
        ReflectionTestUtils.setField(file1, "id", UUID.fromString("441877c9-9853-446a-a1f1-48e1e8f331d7"));
        ReflectionTestUtils.setField(document2, "id", UUID.fromString("5fa85f64-5717-4562-b3fc-2c963f66afa7"));
        ReflectionTestUtils.setField(file2, "id", UUID.fromString("541877c9-9853-446a-a1f1-48e1e8f331d8"));

        when(getDocumentsQuery.get(anyString(), any())).thenReturn(List.of(document1, document2));

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH_DOCUMENTS).accept(MediaType.APPLICATION_JSON)
                                                        .param("correlationId", correlationId)
                                                        .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
            verify(getDocumentsQuery).get(eq(correlationId), any());
        });
    }

    @Test
    void getDocuments_whenUserHasWrongRole_thenReturn403() {
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(SemanticApplicationRole.builder()
                                                      .system("prezius")
                                                      .resource("document")
                                                      .operation("test")
                                                      .build())
                .build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH_DOCUMENTS).accept(MediaType.APPLICATION_JSON)
                                                        .with(authentication(jeapAuthenticationToken))
                                                        .param("correlationId", "123")
                                )
                        .andExpect(status().isForbidden());

            verify(getDocumentsQuery, never()).get(any(), any());
        });
    }

    @Test
    void getDocuments_whenCorrectRole_registrationDocument_thenReturn200() {
        final String expectedResponseBody = TestFileUtils.readResponseString("get_documents_response.json");
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(SemanticApplicationRole.builder()
                                                      .system("prezius")
                                                      .resource("registration-document")
                                                      .operation("read")
                                                      .build())
                .build();

        final var correlationId = "c5d741a5-3649-4a5e-a542-665b27ef9bc6";
        final var file1 = FileGenerator.generate(f -> f.fileName("file1.pdf").fileSize(4L));
        final var file2 = FileGenerator.generate(f -> f.fileName("file2.pdf").fileSize(8L));
        final var document1 = documentGenerator.generate(
                d -> d
                        .correlationId(correlationId)
                        .docType(DocumentType.MATERIAL_CERTIFICATE)
                        .files(List.of(file1))
                                                        );
        final var document2 = documentGenerator.generate(
                d -> d
                        .correlationId(correlationId)
                        .docType(DocumentType.INVOICE)
                        .files(List.of(file2))
                                                        );
        ReflectionTestUtils.setField(document1, "id", UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6"));
        ReflectionTestUtils.setField(file1, "id", UUID.fromString("441877c9-9853-446a-a1f1-48e1e8f331d7"));
        ReflectionTestUtils.setField(document2, "id", UUID.fromString("5fa85f64-5717-4562-b3fc-2c963f66afa7"));
        ReflectionTestUtils.setField(file2, "id", UUID.fromString("541877c9-9853-446a-a1f1-48e1e8f331d8"));

        when(getDocumentsQuery.get(anyString(), any())).thenReturn(List.of(document1, document2));

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH_DOCUMENTS).accept(MediaType.APPLICATION_JSON)
                                                        .param("correlationId", correlationId)
                                                        .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });
    }

    @Test
    void getDocuments_whenNoDocumentsExist_thenReturnEmptyList() {
        final var businessPartnerId = "BP_1234";
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withBusinessPartnerRoles(businessPartnerId, INPUT_READ_ROLE)
                .build();

        final var correlationId = "c5d741a5-3649-4a5e-a542-665b27ef9bc6";

        when(getDocumentsQuery.get(anyString(), any())).thenReturn(List.of());

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH_DOCUMENTS).accept(MediaType.APPLICATION_JSON)
                                                        .param("correlationId", correlationId)
                                                        .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(content().json("{\"documents\":[]}"));
            verify(getDocumentsQuery).get(eq(correlationId), any());
        });
    }

}
