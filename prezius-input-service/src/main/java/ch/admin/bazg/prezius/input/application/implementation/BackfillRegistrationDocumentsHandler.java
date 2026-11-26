package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase;
import ch.admin.bazg.prezius.input.domain.exception.RegistrationDocumentCreationInProgressException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class BackfillRegistrationDocumentsHandler implements BackfillRegistrationDocumentsUseCase {

    private final BackfillRegistrationDocumentProcessor processor;

    @Override
    public List<Result> process(final Input input) {
        return input.registrations().stream()
                .map(registration -> processRegistration(registration, input.dryRun()))
                .toList();
    }

    private Result processRegistration(final RegistrationInput registration, final boolean dryRun) {
        try {
            // The processor proxy commits before returning, so commit failures are isolated too.
            return processor.process(registration, dryRun);
        } catch (RegistrationDocumentCreationInProgressException exception) {
            log.info("Registration document backfill is busy for registration {}", registration.registrationId());
            return new Result(registration.registrationId(), Status.FAILED, exception.getMessage());
        } catch (RuntimeException exception) {
            log.error("Registration document backfill failed for registration {} (dryRun={})",
                    registration.registrationId(), dryRun, exception);
            return new Result(registration.registrationId(), Status.FAILED,
                    dryRun ? "Unable to check existing registration documents; see service logs."
                            : "Creation failed; reconcile Chartera and input data before retrying. See service logs.");
        }
    }
}
