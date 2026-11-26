package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.testenvironment.PactConsumerBase;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CharteraPactConsumerTest extends PactConsumerBase {

    @Autowired
    private CharteraInputRestApiAdapter adapterUnderTest;
    @Autowired
    private PreziusDocumentTypeDtoFactory documentTypeDtoFactory;
    @Autowired
    private PreziusContextTypeDtoFactory contextTypeDtoFactory;

    private static final String PROVIDER = "bazg-input-doc-scs";
    private static final String API_PATH = "/input/api/v2/systems";

    // tokens
    private String jwsContextCreateToken;
    private String jwsContextConfirmToken;
    private String jwsContextDeleteToken;
    private String jwsResourceSystemCreateToken;
    private String jwsDocumentTypeCreateToken;
    private String jwsDocumentReadToken;
    private String jwsDocumentUploadToken;
    private String jwsDocumentDeleteToken;

    // fields provided by input-doc-scs
    private static final String CONTEXT_STATUS_PARAM_NAME = "contextStatus";
    private static final String CORRELATION_ID_PARAM_NAME = "correlationId";
    private static final String DOC_TYPE_ID_PARAM_NAME = "docTypeId";
    private static final String DOCUMENT_ID_PARAM_NAME = "docId";
    private static final String FILE_ID_PARAM_NAME = "fileId";
    private static final String CONTEXT_TYPE_ID_PARAM_NAME = "contextTypeId";
    private static final String SYSTEM_ID_PARAM_NAME = "systemId";

    // values
    private static final PreziusDocumentType DOC_TYPE_INVOICE = PreziusDocumentType.PLRGK;
    private static final String SYSTEM_ID = PreziusSourceSystem.PREZIUS.getSystemId();
    private static final String BUSINESS_PARTNER_ID = "123456789";
    private static final String DOCUMENT_ID = "d5a8718a-c549-48f1-af29-552179ee3057";
    private static final String FILE_ID = "4a87c88f-0639-42b1-9861-34d98faa1420";
    private static final String CORRELATION_ID = "4f505beb-acc6-417f-b734-6944bd3126d6";
    private static final PreziusContextType CONTEXT_TYPE_ID = PreziusContextType.PRVEP;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final String jwsSubject = "inputDocClient";
        jwsContextCreateToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@context_#create");
        jwsContextConfirmToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@context_#confirm");
        jwsContextDeleteToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@context_#delete");
        jwsResourceSystemCreateToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@sourcesystem_#create");
        jwsDocumentTypeCreateToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@documenttype_#create");
        jwsDocumentUploadToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@document_#upload");
        jwsDocumentDeleteToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@document_#delete");
        jwsDocumentReadToken = buildJwsToken(jwsBuilderFactory, jwsSubject, "input_%prezius_@document_#read");
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact createContext(final PactBuilder builder) {
        final String contextCreationJson = objectMapper.writeValueAsString(new CreateContextRequestDto(CONTEXT_TYPE_ID.name(), BUSINESS_PARTNER_ID));
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID);
        final String PROVIDER_STATE = "a documentType with docTypeId ${%s} and contextTypeId ${%s} for system ${%s} exists";
        return builder.
                given(
                        PROVIDER_STATE.formatted(DOC_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID_PARAM_NAME, SYSTEM_ID_PARAM_NAME),
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                body(contextCreationJson).
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsContextCreateToken)).
                                method(HttpMethod.PUT.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.CREATED.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createContext")
    void createContext_whenCallWithRightParameters_thenReceiveStatusCreated() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsContextCreateToken);
        assertDoesNotThrow(() -> adapterUnderTest.createContext(
                CONTEXT_TYPE_ID.name(), CORRELATION_ID, BUSINESS_PARTNER_ID));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact confirmContext(final PactBuilder builder) {
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID, "status");
        final String PROVIDER_STATE = "a context with status {contextStatus}, contextType {contextTypeId} and correlationId {correlationId} exists and a documentType ${docTypeId} exists for system ${systemId}";
        return builder.
                given(
                        PROVIDER_STATE,
                        CONTEXT_STATUS_PARAM_NAME, "OPEN",
                        CORRELATION_ID_PARAM_NAME, CORRELATION_ID,
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                body("\"CONFIRMED\"", MediaType.APPLICATION_JSON_VALUE).
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsContextConfirmToken)).
                                method(HttpMethod.PUT.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.NO_CONTENT.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "confirmContext")
    void confirmContext_whenCallWithRightParameters_thenReceiveStatusNoContent() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsContextConfirmToken);
        assertDoesNotThrow(() -> adapterUnderTest.confirmContext(CORRELATION_ID, BUSINESS_PARTNER_ID));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact deleteContext(final PactBuilder builder) {
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID);
        final String PROVIDER_STATE = "a context with status {contextStatus}, contextType {contextTypeId} and correlationId {correlationId} exists and a documentType ${docTypeId} exists for system ${systemId}";
        return builder.
                given(
                        PROVIDER_STATE,
                        CONTEXT_STATUS_PARAM_NAME, "OPEN",
                        CORRELATION_ID_PARAM_NAME, CORRELATION_ID,
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A DELETE request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsContextDeleteToken)).
                                method(HttpMethod.DELETE.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.NO_CONTENT.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "deleteContext")
    void deleteContext_whenCallWithRightParameters_thenReceiveStatusOk() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsContextDeleteToken);
        assertDoesNotThrow(() -> adapterUnderTest.deleteContext(CORRELATION_ID, BUSINESS_PARTNER_ID));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact createDocument(final PactBuilder builder) {
        final String documentCreationJson = objectMapper.writeValueAsString(new CreateDocumentRequestDto(DOC_TYPE_INVOICE.name(), null));
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID, "documents", DOCUMENT_ID);
        final String PROVIDER_STATE = "a context with status {contextStatus}, contextType {contextTypeId} and correlationId {correlationId} exists and a documentType ${docTypeId} exists for system ${systemId}";
        return builder.
                given(
                        PROVIDER_STATE,
                        CONTEXT_STATUS_PARAM_NAME, "OPEN",
                        CORRELATION_ID_PARAM_NAME, CORRELATION_ID,
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                body(documentCreationJson, "application/json").
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsDocumentUploadToken)).
                                method(HttpMethod.PUT.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.CREATED.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createDocument")
    void createDocument_whenCallWithRightParameters_thenReceiveStatusCreated() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsDocumentUploadToken);
        final var document = mock(Document.class);
        final var controlOffice = mock(ControlOffice.class);
        final var documentType = mock(DocumentType.class);
        when(controlOffice.getTenant()).thenReturn(Tenant.BAZG);
        when(documentType.getCodeByTenant(Tenant.BAZG)).thenReturn(DOC_TYPE_INVOICE.name());
        when(document.getId()).thenReturn(UUID.fromString(DOCUMENT_ID));
        when(document.getCorrelationId()).thenReturn(CORRELATION_ID);
        when(document.getBusinessPartnerId()).thenReturn(BUSINESS_PARTNER_ID);
        when(document.getDocType()).thenReturn(documentType);
        when(document.getControlOffice()).thenReturn(controlOffice);
        assertDoesNotThrow(() -> adapterUnderTest.createDocument(document));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact registerSystem(final PactBuilder builder) {
        final String systemRegistrationJson = objectMapper.writeValueAsString(PreziusSourceSystem.PREZIUS.getRegisterSystemRequestDto());
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId());
        final String PROVIDER_STATE = "no system with systemId ${%s} exists";
        return builder.
                given(PROVIDER_STATE.formatted(SYSTEM_ID_PARAM_NAME), SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                body(systemRegistrationJson).
                                header(HttpHeaders.AUTHORIZATION, "Bearer " + jwsResourceSystemCreateToken).
                                method(HttpMethod.PUT.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.CREATED.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "registerSystem")
    void registerSystem_whenCallWithRightParameters_thenReceiveStatusCreated() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsResourceSystemCreateToken);
        assertDoesNotThrow(() -> adapterUnderTest.registerSystem(PreziusSourceSystem.PREZIUS.getRegisterSystemRequestDto()));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact registerContextType(final PactBuilder builder) {
        final String contextTypeRegistrationJson = objectMapper.writeValueAsString(contextTypeDtoFactory.createDto(CONTEXT_TYPE_ID));
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "context-types", CONTEXT_TYPE_ID.name());
        final String PROVIDER_STATE = "a system with systemId ${%s} exists";
        return builder.
                given(PROVIDER_STATE.formatted(SYSTEM_ID_PARAM_NAME), SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                body(contextTypeRegistrationJson).
                                header(HttpHeaders.AUTHORIZATION, "Bearer " + jwsResourceSystemCreateToken).
                                method(HttpMethod.PUT.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.CREATED.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "registerContextType")
    void registerContextType_whenCallWithRightParameters_thenReceiveStatusCreated() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsResourceSystemCreateToken);
        assertDoesNotThrow(() -> adapterUnderTest.registerContextType(CONTEXT_TYPE_ID.name(), contextTypeDtoFactory.createDto(CONTEXT_TYPE_ID)));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact registerDocType(final PactBuilder builder) {
        final String docTypeRegistrationJson = objectMapper.writeValueAsString(documentTypeDtoFactory.createDto(DOC_TYPE_INVOICE));
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "doc-types", CONTEXT_TYPE_ID.name());
        final String PROVIDER_STATE = "a system with systemId ${%s} exists";
        return builder.
                given(PROVIDER_STATE.formatted(SYSTEM_ID_PARAM_NAME), SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                body(docTypeRegistrationJson).
                                header(HttpHeaders.AUTHORIZATION, "Bearer " + jwsDocumentTypeCreateToken).
                                method(HttpMethod.PUT.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.CREATED.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "registerDocType")
    void registerDocType_whenCallWithRightParameters_thenReceiveStatusCreated() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsDocumentTypeCreateToken);
        assertDoesNotThrow(() -> adapterUnderTest.registerDocType(CONTEXT_TYPE_ID.name(), documentTypeDtoFactory.createDto(DOC_TYPE_INVOICE)));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact uploadFile(final PactBuilder builder) {
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID, "documents", DOCUMENT_ID, "files", FILE_ID);
        final String PROVIDER_STATE = "a file with id {fileId} exists for document docId {docId), documentType {docTypeId}, context Status {contextStatus}, correlationId {correlationId}, contextType {contextTypeId} and system ${systemId} exists";
        return builder.
                given(
                        PROVIDER_STATE,
                        FILE_ID_PARAM_NAME, "4a87c88f-0639-42b1-9861-34d98faa1560",
                        DOCUMENT_ID_PARAM_NAME, DOCUMENT_ID,
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_STATUS_PARAM_NAME, "OPEN",
                        CORRELATION_ID_PARAM_NAME, CORRELATION_ID,
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                body("{\"documentName\": \"test.pdf\", \"content\": \"JVBERi0xLjc=\"}").
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsDocumentUploadToken)).
                                method(HttpMethod.PUT.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.CREATED.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "uploadFile")
    void uploadFile_whenCallWithRightParameters_thenReceiveStatusCreated() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsDocumentUploadToken);
        assertDoesNotThrow(() -> adapterUnderTest.uploadFile(CORRELATION_ID, UUID.fromString(DOCUMENT_ID), UUID.fromString(FILE_ID), BUSINESS_PARTNER_ID, "JVBERi0xLjc=", "test.pdf"));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact deleteFile(final PactBuilder builder) {
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID, "documents", DOCUMENT_ID, "files", FILE_ID);
        final String PROVIDER_STATE = "a file with id {fileId} exists for document docId {docId), documentType {docTypeId}, context Status {contextStatus}, correlationId {correlationId}, contextType {contextTypeId} and system ${systemId} exists";
        return builder.
                given(
                        PROVIDER_STATE,
                        FILE_ID_PARAM_NAME, FILE_ID,
                        DOCUMENT_ID_PARAM_NAME, DOCUMENT_ID,
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_STATUS_PARAM_NAME, "OPEN",
                        CORRELATION_ID_PARAM_NAME, CORRELATION_ID,
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A DELETE request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsDocumentDeleteToken)).
                                method(HttpMethod.DELETE.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.OK.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "deleteFile")
    void deleteFile_whenCallWithRightParameters_thenReceiveStatusOk() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsDocumentDeleteToken);
        assertDoesNotThrow(() -> adapterUnderTest.deleteFile(CORRELATION_ID, UUID.fromString(DOCUMENT_ID), UUID.fromString(FILE_ID), BUSINESS_PARTNER_ID));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact deleteDocument(final PactBuilder builder) {
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID, "documents", DOCUMENT_ID);
        final String PROVIDER_STATE = "a document with id {docId} for a context with status {contextStatus}, correlationId {correlationId}, documentType ${docTypeId}, contextType {contextTypeId} and system ${systemId} exists";
        return builder.
                given(
                        PROVIDER_STATE,
                        DOCUMENT_ID_PARAM_NAME, DOCUMENT_ID,
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_STATUS_PARAM_NAME, "OPEN",
                        CORRELATION_ID_PARAM_NAME, CORRELATION_ID,
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A DELETE request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsDocumentDeleteToken)).
                                method(HttpMethod.DELETE.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.OK.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "deleteDocument")
    void deleteDocument_whenCallWithRightParameters_thenReceiveStatusOk() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsDocumentDeleteToken);
        assertDoesNotThrow(() -> adapterUnderTest.deleteDocument(CORRELATION_ID, UUID.fromString(DOCUMENT_ID), BUSINESS_PARTNER_ID));
    }

    @Pact(consumer = CONSUMER, provider = PROVIDER)
    private V4Pact downloadFile(final PactBuilder builder) {
        final String path = buildPath(API_PATH, PreziusSourceSystem.PREZIUS.getSystemId(), "contexts", CORRELATION_ID, "documents", DOCUMENT_ID, "files",
                                      FILE_ID);
        final String PROVIDER_STATE = "a file with id {fileId} exists for document docId {docId), documentType {docTypeId}, context Status {contextStatus}, correlationId {correlationId}, contextType {contextTypeId} and system ${systemId} exists";
        return builder.
                given(
                        PROVIDER_STATE,
                        FILE_ID_PARAM_NAME, FILE_ID,
                        DOCUMENT_ID_PARAM_NAME, DOCUMENT_ID,
                        DOC_TYPE_ID_PARAM_NAME, DOC_TYPE_INVOICE.name(),
                        CONTEXT_STATUS_PARAM_NAME, "OPEN",
                        CORRELATION_ID_PARAM_NAME, CORRELATION_ID,
                        CONTEXT_TYPE_ID_PARAM_NAME, CONTEXT_TYPE_ID.name(),
                        SYSTEM_ID_PARAM_NAME, SYSTEM_ID).
                expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder.
                        withRequest(httpRequestBuilder -> httpRequestBuilder.
                                headers(Map.of("X-Bp-ID", BUSINESS_PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + jwsDocumentReadToken)).
                                method(HttpMethod.GET.name()).
                                path(path)).
                        willRespondWith(httpResponseBuilder -> httpResponseBuilder.
                                status(HttpStatus.OK.value()))).
                toPact();
    }

    @Test
    @PactTestFor(pactMethod = "downloadFile")
    void downloadFile_whenCallWithRightParameters_thenReceiveStatusOk() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(jwsDocumentReadToken);
        assertDoesNotThrow(() -> adapterUnderTest.downloadFile(CORRELATION_ID, UUID.fromString(DOCUMENT_ID), UUID.fromString(FILE_ID), BUSINESS_PARTNER_ID));
    }

    protected String buildJwsToken(final JwsBuilderFactory jwsBuilderFactory, final String subject, final String... roles) {
        return jwsBuilderFactory
                .createValidForFixedLongPeriodBuilder(subject, JeapAuthenticationContext.SYS)
                .withUserRoles(roles)
                .build()
                .serialize();
    }

    protected String buildPath(final String... segments) {
        return String.join("/", segments);
    }
}
