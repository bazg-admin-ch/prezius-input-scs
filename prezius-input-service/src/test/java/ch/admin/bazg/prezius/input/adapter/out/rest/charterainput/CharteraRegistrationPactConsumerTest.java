package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.application.ports.out.external.RegisterExternalDocumentContextPort;
import ch.admin.bazg.prezius.input.testenvironment.PactConsumerBase;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Map;
import java.util.UUID;

class CharteraRegistrationPactConsumerTest extends PactConsumerBase {

    private static final String PROVIDER = "bazg-input-doc-scs";
    private static final String BASE_PATH = "/input/api/v2/systems/prezius";
    private static final String REGISTRATION_ID = "4f505beb-acc6-417f-b734-6944bd3126d6";
    private static final String DOCUMENT_ID = "d5a8718a-c549-48f1-af29-552179ee3057";
    private static final String PARTNER_ID = "123456789";

    @Autowired
    private CharteraInputRestApiAdapter adapterUnderTest;
    @Autowired
    private PreziusContextTypeDtoFactory contextTypeDtoFactory;
    @Autowired
    private PreziusDocumentTypeDtoFactory documentTypeDtoFactory;
    private String token;

    // Type registration is exercised explicitly against each Pact mock, after startup.
    @MockitoBean
    private RegisterExternalDocumentContextPort registerExternalDocumentContextPort;

    @BeforeEach
    void setUp(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        token = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("inputDocClient", JeapAuthenticationContext.SYS)
                .withUserRoles("input_%prezius_@context_#create", "input_%prezius_@document_#upload",
                        "input_%prezius_@sourcesystem_#create", "input_%prezius_@documenttype_#create")
                .build().serialize();
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(token);
    }

    @Pact(consumer = "bazg-prezius-input-scs", provider = PROVIDER)
    private V4Pact createRegistrationContext(final PactBuilder builder) {
        return builder.given("a documentType with docTypeId ${docTypeId} and contextTypeId ${contextTypeId} for system ${systemId} exists",
                        "docTypeId", "MBAAB", "contextTypeId", "PRDMP", "systemId", "prezius")
                .expectsToReceiveHttpInteraction("Create a registration PRDMP context with its business partner", interaction -> interaction
                        .withRequest(request -> request.method("PUT").path(BASE_PATH + "/contexts/" + REGISTRATION_ID)
                                .headers(headers())
                                .body("{\"contextTypeId\":\"PRDMP\",\"customerRef\":\"123456789\"}", "application/json"))
                        .willRespondWith(response -> response.status(201)))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createRegistrationContext")
    void createContext_whenRegistration_thenSendPrdmpAndActualPartner() {
        adapterUnderTest.createContext("PRDMP", REGISTRATION_ID, PARTNER_ID);
    }

    @Pact(consumer = "bazg-prezius-input-scs", provider = PROVIDER)
    private V4Pact createRegistrationDocument(final PactBuilder builder) {
        return builder.given("a context with status {contextStatus}, contextType {contextTypeId} and correlationId {correlationId} exists and a documentType ${docTypeId} exists for system ${systemId}",
                        "contextStatus", "OPEN", "contextTypeId", "PRDMP", "correlationId", REGISTRATION_ID,
                        "docTypeId", "MBAAB", "systemId", "prezius")
                .expectsToReceiveHttpInteraction("Create an MBAAB registration document with its business partner", interaction -> interaction
                        .withRequest(request -> request.method("PUT").path(BASE_PATH + "/contexts/" + REGISTRATION_ID + "/documents/" + DOCUMENT_ID)
                                .headers(headers()).body("{\"docTypeId\":\"MBAAB\",\"description\":null}", "application/json"))
                        .willRespondWith(response -> response.status(201)))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createRegistrationDocument")
    void createDocument_whenRegistration_thenSendMbaabAndActualPartner() {
        final var document = Document.createNew(REGISTRATION_ID, PARTNER_ID, null, ControlOffice.ZEMK,
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS, DocumentSource.REGISTRATION);
        ReflectionTestUtils.setField(document, "id", UUID.fromString(DOCUMENT_ID));

        adapterUnderTest.createDocument(document);
    }

    @Pact(consumer = "bazg-prezius-input-scs", provider = PROVIDER)
    private V4Pact registerRegistrationContextType(final PactBuilder builder) {
        return builder.given("a system with systemId ${systemId} exists", "systemId", "prezius")
                .expectsToReceiveHttpInteraction("Register PRDMP context type with confirmation strategy", interaction -> interaction
                        .withRequest(request -> request.method("PUT").path(BASE_PATH + "/context-types/PRDMP")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .body(objectMapper.writeValueAsString(contextTypeDtoFactory.createDto(PreziusContextType.PRDMP)), "application/json"))
                        .willRespondWith(response -> response.status(201)))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "registerRegistrationContextType")
    void registerContextType_whenRegistration_thenRegisterPrdmp() {
        adapterUnderTest.registerContextType("PRDMP", contextTypeDtoFactory.createDto(PreziusContextType.PRDMP));
    }

    @Pact(consumer = "bazg-prezius-input-scs", provider = PROVIDER)
    private V4Pact registerRegistrationDocumentType(final PactBuilder builder) {
        return builder.given("a system with systemId ${systemId} exists", "systemId", "prezius")
                .expectsToReceiveHttpInteraction("Register MBAAB document type and PREZIUS_MBAAB archive metadata", interaction -> interaction
                        .withRequest(request -> request.method("PUT").path(BASE_PATH + "/doc-types/MBAAB")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .body(objectMapper.writeValueAsString(documentTypeDtoFactory.createDto(PreziusDocumentType.MBAAB)), "application/json"))
                        .willRespondWith(response -> response.status(201)))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "registerRegistrationDocumentType")
    void registerDocType_whenRegistration_thenRegisterMbaab() {
        adapterUnderTest.registerDocType("MBAAB", documentTypeDtoFactory.createDto(PreziusDocumentType.MBAAB));
    }

    private Map<String, String> headers() {
        return Map.of("X-Bp-ID", PARTNER_ID, HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
