package ch.admin.bazg.prezius.input.adapter.in.rest.test;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "CreateContextAndDocumentsUseCase Test API")
@RestController
@RequestMapping("/test-api")
@RequiredArgsConstructor
@Profile("!prod")
class TriggerCreateContextAndDocumentsUseCaseTestRestController {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Operation(
            summary = "Trigger CreateContextAndDocumentsUseCase",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = EXAMPLE_SWAGGER_REQUEST_BODY))))
    @PutMapping(value = "/trigger-create-context-and-documents-usecase")
    @PreAuthorize("hasRole('errorhandling', 'retry')")
    public void synchronizeBusinessPartners(@Valid @RequestBody final CreateContextAndDocumentsDto requestBody) {
        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                requestBody.documentSource(),
                requestBody.correlationId(),
                requestBody.controlOffice(),
                requestBody.businessPartnerId(),
                requestBody.intermediaryBusinessPartnerId(),
                null
        ));
    }

    record CreateContextAndDocumentsDto(
            String correlationId,
            DocumentSource documentSource,
            ControlOffice controlOffice,
            String businessPartnerId,
            String intermediaryBusinessPartnerId
    ) {

    }

    private static final String EXAMPLE_SWAGGER_REQUEST_BODY = """
            {
              "correlationId": "bb83bb61-49f3-4733-81c3-35e6b30431a9",
              "documentSource": "ANALYSIS_SERIES",
              "controlOffice": "GDPC",
              "businessPartnerId": "1234567",
              "intermediaryBusinessPartnerId": null
            }
            """;
}
