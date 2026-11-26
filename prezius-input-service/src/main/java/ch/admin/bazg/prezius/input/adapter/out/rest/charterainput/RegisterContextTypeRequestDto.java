package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Builder
@Schema(description = "Anforderung zum Anlegen eines Kontexttypes in INPUT.")
record RegisterContextTypeRequestDto(
        @Schema(description = "Definiert mit welcher Archiv Strategy Kontexte mit diesem Typen erstellt werden sollen")
        @NotNull
        ArchiveStrategy archiveStrategy,

        @Schema(description = "Es muss für jede Sprache (DE,FR,IT,EN) eine Beschreibung definiert werden")
        @NotNull
        @Size(min = 4, max = 4)
        @Valid
        List<ContextTypeDescriptionDto> contextTypeNames) {

    @Builder
    @Validated
    public record ContextTypeDescriptionDto(
            @NotNull
            @Schema(description = "Definiert die Sprache für die Werte")
            Language language,

            @Schema(description = "Name des Kontexttypes")
            @NotEmpty
            String name,

            @Schema(description = "Beschreibung des Kontexttypes in der definierten Sprache")
            @NotEmpty
            String description) {
    }

}
