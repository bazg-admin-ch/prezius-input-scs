package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.ApplicationRequiredDocumentsChangedReference;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.BusinessPartnerReference;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.PreziusDraftApplicationRequiredDocumentsChangedEvent;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.PreziusDraftApplicationRequiredDocumentsChangedEventReferences;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.PreziusDraftApplicationRequiredDocumentsChangedPayload;
import ch.admin.bazg.prezius.input.application.ports.in.SynchronizeRequiredDocumentsUseCase;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.EXTRACT_OF_COMMERCIAL_REGISTER;
import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.MARK_IMAGE;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusDraftApplicationRequiredDocumentsChangedEventAdapterTest {

    private static final String APPLICATION_ID = "test-application-id";
    private static final String BUSINESS_PARTNER_ID = "test-bp-id";

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusDraftApplicationRequiredDocumentsChangedEventAdapter adapterUnderTest;

    @Mock
    private SynchronizeRequiredDocumentsUseCase synchronizeRequiredDocumentsUseCase;

    @Test
    void givenEventWithRequiredSubmissionDocumentTypes_whenProcess_thenSynchronizeRequiredDocumentsWithExtractedFields() {
        adapterUnderTest.process(createEvent(List.of("EXTRACT_OF_COMMERCIAL_REGISTER", "MARK_IMAGE")));

        verify(synchronizeRequiredDocumentsUseCase).process(new SynchronizeRequiredDocumentsUseCase.Input(
                APPLICATION_ID, BUSINESS_PARTNER_ID, Set.of(EXTRACT_OF_COMMERCIAL_REGISTER, MARK_IMAGE)));
    }

    @Test
    void givenEventWithoutRequiredSubmissionDocumentTypes_whenProcess_thenSynchronizeRequiredDocumentsWithEmptySet() {
        adapterUnderTest.process(createEvent(List.of()));

        verify(synchronizeRequiredDocumentsUseCase).process(new SynchronizeRequiredDocumentsUseCase.Input(
                APPLICATION_ID, BUSINESS_PARTNER_ID, Set.<DocumentType>of()));
    }

    private static PreziusDraftApplicationRequiredDocumentsChangedEvent createEvent(final List<String> requiredSubmissionDocumentTypes) {
        final var event = new PreziusDraftApplicationRequiredDocumentsChangedEvent();
        event.setReferences(PreziusDraftApplicationRequiredDocumentsChangedEventReferences.newBuilder()
                .setApplicationReference(ApplicationRequiredDocumentsChangedReference.newBuilder()
                        .setApplicationId(APPLICATION_ID)
                        .setApplicationBusinessId("test-business-id")
                        .build())
                .setBusinessPartnerReference(BusinessPartnerReference.newBuilder().setBusinessPartnerId(BUSINESS_PARTNER_ID).build())
                .build());
        event.setPayload(PreziusDraftApplicationRequiredDocumentsChangedPayload.newBuilder().setRequiredSubmissionDocumentTypes(requiredSubmissionDocumentTypes).build());
        return event;
    }
}
