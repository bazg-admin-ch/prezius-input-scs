package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.Collection;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
record RegisterSystemRequestDto(
        @Schema(description = "Es muss für jede Sprache (DE,FR,IT,EN) eine Beschreibung definiert werden")
        @NotNull
        @Size(min = 4, max = 4)
        @Valid
        Collection<SystemDescriptionDto> descriptions) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record SystemDescriptionDto(
            @Schema(description = "Definiert die Sprache für die Werte")
            @NotNull
            Language language,

            @Schema(description = "Name des Systems in der definierten Sprache (z.B. DE=Verbrauchssteuerplattform")
            @NotEmpty
            String name,

            @Schema(description = "Beschreibung des Systems in der definierten Sprache")
            @NotEmpty
            String description) {
    }
}
