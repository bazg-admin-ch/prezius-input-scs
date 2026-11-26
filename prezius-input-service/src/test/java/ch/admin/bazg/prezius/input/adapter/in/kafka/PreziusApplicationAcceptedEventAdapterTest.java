package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.application.accepted.v1.ApplicationAcceptedReference;
import ch.admin.bazg.prezius.event.application.accepted.v1.ApplicationType;
import ch.admin.bazg.prezius.event.application.accepted.v1.BusinessPartnerReference;
import ch.admin.bazg.prezius.event.application.accepted.v1.PreziusApplicationAcceptedEvent;
import ch.admin.bazg.prezius.event.application.accepted.v1.PreziusApplicationAcceptedEventReferences;
import ch.admin.bazg.prezius.event.application.accepted.v1.PreziusApplicationAcceptedPayload;
import ch.admin.bazg.prezius.event.application.accepted.v1.RegistrationDetailType;
import ch.admin.bazg.prezius.input.application.ports.in.AddDocumentsForExistingContextUseCase;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.PHYSICAL_MARK_IMAGE;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PreziusApplicationAcceptedEventAdapterTest {

    private static final String APPLICATION_ID = "test-application-id";
    private static final String BUSINESS_PARTNER_ID = "test-bp-id";

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusApplicationAcceptedEventAdapter adapterUnderTest;

    @Mock
    private AddDocumentsForExistingContextUseCase addDocumentsForExistingContextUseCase;

    @Test
    void givenApprovalDocumentTypes_whenProcess_thenAddDocumentsForExistingContext() {
        adapterUnderTest.process(createEvent(List.of("PHYSICAL_MARK_IMAGE")));

        verify(addDocumentsForExistingContextUseCase).process(new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION, APPLICATION_ID, ControlOffice.ZEMK, BUSINESS_PARTNER_ID, null, Set.of(PHYSICAL_MARK_IMAGE)));
    }

    @Test
    void givenEmptyApprovalDocumentTypes_whenProcess_thenNoDocumentsAdded() {
        adapterUnderTest.process(createEvent(List.of()));

        verifyNoInteractions(addDocumentsForExistingContextUseCase);
    }

    private static PreziusApplicationAcceptedEvent createEvent(final List<String> requiredApprovalDocumentTypes) {
        return createEvent(APPLICATION_ID, ApplicationType.NEW_REGISTRATION, RegistrationDetailType.RESPONSIBILITY_MARK, requiredApprovalDocumentTypes);
    }

    private static PreziusApplicationAcceptedEvent createEvent(final String applicationId, final ApplicationType applicationType,
                                                              final RegistrationDetailType registrationDetailType,
                                                              final List<String> requiredApprovalDocumentTypes) {
        final var event = new PreziusApplicationAcceptedEvent();
        event.setReferences(PreziusApplicationAcceptedEventReferences.newBuilder()
                .setApplicationReference(ApplicationAcceptedReference.newBuilder()
                        .setApplicationId(applicationId)
                        .setApplicationBusinessId("test-business-id")
                        .setRegistrationDetailType(registrationDetailType)
                        .setApplicationType(applicationType)
                        .build())
                .setBusinessPartnerReference(BusinessPartnerReference.newBuilder().setBusinessPartnerId(BUSINESS_PARTNER_ID).build())
                .build());
        if (requiredApprovalDocumentTypes != null) {
            event.setPayload(PreziusApplicationAcceptedPayload.newBuilder().setRequiredApprovalDocumentTypes(requiredApprovalDocumentTypes).build());
        }
        return event;
    }
}
