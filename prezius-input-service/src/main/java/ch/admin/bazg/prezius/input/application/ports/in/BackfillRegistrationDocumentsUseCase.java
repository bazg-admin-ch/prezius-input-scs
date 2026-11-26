package ch.admin.bazg.prezius.input.application.ports.in;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface BackfillRegistrationDocumentsUseCase {

    List<Result> process(@Valid @NotNull Input input);

    record Input(@NotEmpty List<@NotNull @Valid RegistrationInput> registrations, boolean dryRun) {}

    record RegistrationInput(@NotNull UUID registrationId, String businessPartnerId) {}

    record Result(UUID registrationId, Status status, String reason) {}

    enum Status {
        WOULD_CREATE, CREATED, SKIPPED, FAILED
    }
}
