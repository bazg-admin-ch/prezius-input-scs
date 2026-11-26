package ch.admin.bazg.prezius.input.cdc;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.AllowOverridePactUrl;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.query.GetFilesCountQuery;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.external.RegisterExternalDocumentContextPort;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import ch.admin.bazg.prezius.input.domain.PreziusDocumentGroup;
import ch.admin.bazg.prezius.input.domain.StorageHelper;
import ch.admin.bazg.prezius.input.testenvironment.generator.PdfFileSample;
import ch.admin.bit.jeap.security.test.jws.JwsBuilder;
import ch.admin.bit.jeap.security.test.resource.configuration.JeapOAuth2IntegrationTestResourceConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_CHARTERA_INPUT;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.TEST;
import static org.mockito.Mockito.when;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {
                "jeap.security.oauth2.resourceserver.authorization-server.issuer=" + JwsBuilder.DEFAULT_ISSUER,
                "jeap.security.oauth2.resourceserver.authorization-server.jwk-set-uri=http://localhost:8081/prezius-input/.well-known/jwks.json"
        }
)
@Import({JeapOAuth2IntegrationTestResourceConfiguration.class})
@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_CHARTERA_INPUT})
@Provider("bazg-prezius-input-scs")
@PactBroker(providerBranch = "master")
@AllowOverridePactUrl // Allow externally specified pact url to override other consumer version selectors.
@TestExecutionListeners(value = {TrustStorePropertyListener.class}, mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS)
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class InputPactProviderTest {

    private static final String POSITION_ID = "c8f05ef5-8d03-402a-9b50-3004874a17ec";
    private static final String FILE_ID = "b6a7b9bd-b8f2-4c25-9a68-d8865aa2ff74";
    private static final String DOCMENT_CORRELATION_ID = "PACT_123";
    private static final String MARK_IMAGE_APPLICATION_ID = "a3b5c7d9-e1f2-4a5b-8c9d-0e1f2a3b4c5d";
    private static final DocumentType DOCUMENT_TYPE = DocumentType.TEST_REPORT;

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @MockitoBean
    private RegisterExternalDocumentContextPort registerExternalDocumentContextPort;

    @MockitoBean
    private GetFilesCountQuery getFilesCountQuery;
    @Autowired private StorageHelper storageHelper;

    @BeforeEach
    void setUp(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.setTarget(new HttpTestTarget("localhost", 8081, "/"));
        }
    }

    // This will verify this provider against all the pacts defined in the pact broker for this provider
    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void testPacts(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.verifyInteraction();
        }
    }

    // Some (most) interactions need the provider to be in a certain state for a successful test of the interaction. For each
    // such provider state a method needs to be provided that puts the provider in the required state. The state names defined
    // here and the state names used by the consumers in their interaction specifications must match, obviously.

    @State("A fileCount for position with id " + POSITION_ID + " present")
    void getFileCountForPosition() {
        when(getFilesCountQuery.getByCorrelationId(POSITION_ID, PreziusDocumentGroup.POSITION.getDocumentTypes()))
                .thenReturn(2);
    }

    @State("A fileCount for position with id " + POSITION_ID + " and complaint present")
    void getFileCountForPositionWithComplaint() {
        when(getFilesCountQuery.getByCorrelationId(POSITION_ID, PreziusDocumentGroup.COMPLAINT.getDocumentTypes()))
                .thenReturn(2);
    }

    @State("A PDF content for file " + FILE_ID + " is present")
    void getFileContent() {
        final var file = FileGenerator.generate(f -> f.fileName("file.pdf").document(null).fileSize(1L));
        ReflectionTestUtils.setField(file, "id", UUID.fromString(FILE_ID));
        final var storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file)).correlationId(DOCMENT_CORRELATION_ID).docType(DOCUMENT_TYPE)));
        final var output = new ProcessExternalDocumentsPort.Output("application/pdf", "file.pdf", Base64.getEncoder().encodeToString(PdfFileSample.pdfContent));

        when(processExternalDocumentsPort.downloadFile(DOCMENT_CORRELATION_ID, storedDocument.getId(), file.getId(), storedDocument.getBusinessPartnerId()))
                .thenReturn(Optional.of(output));
    }

    @State("A mark image exists for application " + MARK_IMAGE_APPLICATION_ID)
    void getMarkImage() {
        final var file = FileGenerator.generate(f -> f.fileName("mark.png").document(null).fileSize(1L));
        final var storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file))
                .correlationId(MARK_IMAGE_APPLICATION_ID)
                .docType(DocumentType.MARK_IMAGE)));
        final var output = new ProcessExternalDocumentsPort.Output(
                "image/png",
                "mark.png",
                Base64.getEncoder().encodeToString(new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47})
        );

        when(processExternalDocumentsPort.downloadFile(
                MARK_IMAGE_APPLICATION_ID,
                storedDocument.getId(),
                file.getId(),
                storedDocument.getBusinessPartnerId()
        )).thenReturn(Optional.of(output));
    }

    @State(value = "A PDF content for file ${fileId} and document ${documentCorrelationId} is present")
    void storeFileAndDocument(final Map<String, String> stateParameters) {
        final var fileId = UUID.fromString(stateParameters.get("fileId"));
        final var documentCorrelationId = stateParameters.get("documentCorrelationId");
        final var file = FileGenerator.generate(f -> f.fileName("file.pdf").document(null).fileSize(1L));
        ReflectionTestUtils.setField(file, "id", fileId);
        final var storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file)).correlationId(documentCorrelationId).docType(DOCUMENT_TYPE)));
        final var output = new ProcessExternalDocumentsPort.Output("application/pdf", "file.pdf", Base64.getEncoder().encodeToString(PdfFileSample.pdfContent));

        when(processExternalDocumentsPort.downloadFile(documentCorrelationId, storedDocument.getId(), file.getId(), storedDocument.getBusinessPartnerId()))
                .thenReturn(Optional.of(output));
    }
}
