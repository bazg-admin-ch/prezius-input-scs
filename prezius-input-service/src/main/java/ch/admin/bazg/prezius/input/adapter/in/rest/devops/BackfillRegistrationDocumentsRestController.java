package ch.admin.bazg.prezius.input.adapter.in.rest.devops;

import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Tag(name = "Registration document backfill DevOps API")
@RestController
@RequestMapping("/devops-api")
@RequiredArgsConstructor
class BackfillRegistrationDocumentsRestController {

    private final BackfillRegistrationDocumentsUseCase backfillRegistrationDocumentsUseCase;

    @Operation(summary = "Backfill registration document contexts", description = "Synchronously processes a manually batched UTF-8 CSV export "
            + "of non-deleted registrations. Comma-separated headers: registrationId,businessPartnerId. Empty partner cells use none. "
            + "The complete file is validated before processing; invalid CSV returns 400 with a row number. "
            + "Entries then run independently. Reconcile failed creations before retrying.")
    @PostMapping(value = "/backfill-registration-documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated() and hasRole('errorhandling', 'retry')")
    public BackfillResponse backfill(
            @Parameter(description = "UTF-8 CSV file with registrationId and businessPartnerId headers")
            @RequestPart("file") final MultipartFile file,
            @RequestParam("dryRun") final boolean dryRun) throws IOException {
        final List<BackfillRegistrationDocumentsUseCase.RegistrationInput> registrations;
        try (final var stream = file.getInputStream()) {
            registrations = RegistrationBackfillCsv.parse(stream);
        }
        final var input = new BackfillRegistrationDocumentsUseCase.Input(registrations, dryRun);
        final var results = backfillRegistrationDocumentsUseCase.process(input).stream()
                .map(result -> new RegistrationResult(result.registrationId(), result.status().name(), result.reason()))
                .toList();
        return new BackfillResponse(results);
    }

    record BackfillResponse(List<RegistrationResult> results) {}

    record RegistrationResult(UUID registrationId, String status, String reason) {}
}
