package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.application.ApplicationCreatedReference;
import ch.admin.bazg.prezius.event.application.ApplicationFlowType;
import ch.admin.bazg.prezius.event.application.ApplicationType;
import ch.admin.bazg.prezius.event.application.BusinessPartnerReference;
import ch.admin.bazg.prezius.event.application.PreziusApplicationCreatedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationCreatedEventReferences;
import ch.admin.bazg.prezius.event.application.PreziusApplicationCreatedPayload;
import ch.admin.bazg.prezius.event.application.RegistrationDetailType;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.EXTRACT_OF_COMMERCIAL_REGISTER;
import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.MARK_IMAGE;
import static java.util.stream.Collectors.toSet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class PreziusApplicationCreatedEventAdapterTest {

    private static final String APPLICATION_ID = "test-application-id";
    private static final String BUSINESS_PARTNER_ID = "test-bp-id";

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusApplicationCreatedEventAdapter adapterUnderTest;

    @Mock
    private CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Test
    void givenRequiredDocumentTypes_whenProcess_thenCreateContextAndDocumentsWithRequiredTypes() {
        adapterUnderTest.process(createEvent(ApplicationType.NEW_REGISTRATION, List.of("EXTRACT_OF_COMMERCIAL_REGISTER", "MARK_IMAGE")));

        verify(createContextAndDocumentsUseCase).process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION, APPLICATION_ID, ControlOffice.ZEMK, BUSINESS_PARTNER_ID, null,
                Set.of(EXTRACT_OF_COMMERCIAL_REGISTER, MARK_IMAGE)));
    }

    @Test
    void givenEmptyRequiredDocumentTypes_whenProcess_thenNoContextCreated() {
        adapterUnderTest.process(createEvent(ApplicationType.NEW_REGISTRATION, List.of()));

        verifyNoInteractions(createContextAndDocumentsUseCase);
    }

    @ParameterizedTest(name = "{0} / {1}")
    @MethodSource("registrationApplicationArguments")
    void givenRegistrationApplication_whenProcess_thenForwardExactRequiredDocuments(
            final RegistrationDetailType registrationDetailType,
            final ApplicationType applicationType,
            final List<String> requiredDocumentTypes) {
        final var applicationId = registrationDetailType.name() + "-" + applicationType.name();
        final var applicationFlowType = applicationType == ApplicationType.RENEWAL ? ApplicationFlowType.SHORT : ApplicationFlowType.FULL;
        final var event = createEvent(applicationId, applicationType, registrationDetailType, applicationFlowType, requiredDocumentTypes);

        adapterUnderTest.process(event);

        final var expectedDocumentTypes = requiredDocumentTypes.stream()
                .map(DocumentType::valueOf)
                .collect(toSet());
        verify(createContextAndDocumentsUseCase).process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION, applicationId, ControlOffice.ZEMK, BUSINESS_PARTNER_ID, null, expectedDocumentTypes));
        verifyNoMoreInteractions(createContextAndDocumentsUseCase);
    }

    @Test
    void givenDeletionApplication_whenProcess_thenIgnoreEventAndLogApplication() {
        final var logger = (Logger) LoggerFactory.getLogger(PreziusApplicationCreatedEventAdapter.class);
        final var logAppender = new ListAppender<ILoggingEvent>();
        logAppender.start();
        logger.addAppender(logAppender);
        try {
            adapterUnderTest.process(createEvent(APPLICATION_ID, ApplicationType.DELETION,
                    RegistrationDetailType.INDIVIDUAL_MELTERS_LICENCE, ApplicationFlowType.DELETION, List.of()));

            verifyNoInteractions(createContextAndDocumentsUseCase);
            assertThat(logAppender.list)
                    .extracting(ILoggingEvent::getFormattedMessage)
                    .containsExactly("Ignoring PreziusApplicationCreatedEvent for DELETION application " + APPLICATION_ID);
        } finally {
            logger.detachAppender(logAppender);
            logAppender.stop();
        }
    }

    private static Stream<Arguments> registrationApplicationArguments() {
        return Stream.of(
                Arguments.of(RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK, ApplicationType.NEW_REGISTRATION,
                        List.of("EXTRACT_OF_COMMERCIAL_REGISTER", "MARK_IMAGE")),
                Arguments.of(RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK, ApplicationType.RENEWAL,
                        List.of("EXTRACT_OF_COMMERCIAL_REGISTER")),
                Arguments.of(RegistrationDetailType.INDIVIDUAL_MELTERS_LICENCE, ApplicationType.RENEWAL,
                        List.of("EXTRACT_OF_COMMERCIAL_REGISTER")),
                Arguments.of(RegistrationDetailType.INDIVIDUAL_MELTERS_LICENCE, ApplicationType.NEW_REGISTRATION,
                        List.of("EXTRACT_OF_COMMERCIAL_REGISTER", "MARK_IMAGE"))
        );
    }

    private static PreziusApplicationCreatedEvent createEvent(final ApplicationType applicationType, final List<String> requiredDocumentTypes) {
        return createEvent(APPLICATION_ID, applicationType, RegistrationDetailType.RESPONSIBILITY_MARK, ApplicationFlowType.FULL, requiredDocumentTypes);
    }

    private static PreziusApplicationCreatedEvent createEvent(final String applicationId, final ApplicationType applicationType,
                                                             final RegistrationDetailType registrationDetailType,
                                                             final ApplicationFlowType applicationFlowType,
                                                             final List<String> requiredDocumentTypes) {
        final var event = new PreziusApplicationCreatedEvent();
        event.setReferences(PreziusApplicationCreatedEventReferences.newBuilder()
                .setApplicationReference(ApplicationCreatedReference.newBuilder()
                        .setApplicationId(applicationId)
                        .setApplicationBusinessId("test-business-id")
                        .setRegistrationDetailType(registrationDetailType)
                        .setApplicationType(applicationType)
                        .setApplicationFlowType(applicationFlowType)
                        .build())
                .setBusinessPartnerReference(BusinessPartnerReference.newBuilder().setBusinessPartnerId(BUSINESS_PARTNER_ID).build())
                .build());
        if (requiredDocumentTypes != null) {
            event.setPayload(PreziusApplicationCreatedPayload.newBuilder().setRequiredDocumentTypes(requiredDocumentTypes).build());
        }
        return event;
    }
}
