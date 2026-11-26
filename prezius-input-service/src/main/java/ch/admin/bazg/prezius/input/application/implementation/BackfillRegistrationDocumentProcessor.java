package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.RegistrationInput;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Result;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Status;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
class BackfillRegistrationDocumentProcessor {

    private final GetDocumentsPort getDocumentsPort;
    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Result process(final RegistrationInput registration, final boolean dryRun) {
        final String correlationId = registration.registrationId().toString();
        if (dryRun) {
            final var existingDocument = getDocumentsPort.getByCorrelationIdAndType(
                    correlationId, DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS);
            return existingDocument.isPresent() ? skipped(registration)
                    : new Result(registration.registrationId(), Status.WOULD_CREATE, null);
        }

        final var creationInput = new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.REGISTRATION, correlationId, ControlOffice.ZEMK, registration.businessPartnerId(),
                null, Set.of(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS));
        final var output = createContextAndDocumentsUseCase.process(creationInput);
        return output.created() ? new Result(registration.registrationId(), Status.CREATED, null) : skipped(registration);
    }

    private Result skipped(final RegistrationInput registration) {
        return new Result(registration.registrationId(), Status.SKIPPED, "Registration document already exists.");
    }
}
