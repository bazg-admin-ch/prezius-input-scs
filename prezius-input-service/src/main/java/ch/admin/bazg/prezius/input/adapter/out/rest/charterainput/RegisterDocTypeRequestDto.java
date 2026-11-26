package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.Collection;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
@Schema(description = "Anforderung zum Anlegen eines Dokumenttyps in INPUT.")
record RegisterDocTypeRequestDto(
        @NotNull
        @Schema(description = "Informationen über den Typ der hochgeladenen Dokumente")
        @Valid
        RegisterDocTypeRequestDto.DocumentDto document,

        @Schema(description = "Informationen über das Archiv. Muss definiert werden, wenn archiveStrategy = CONFIRM")
        @Valid
        RegisterDocTypeRequestDto.ArchiveDto archive) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record DocumentDto(
            @Schema(description = "Name der Ressource aus der Applikationsrolle")
            @NotEmpty
            @Pattern(regexp = DOC_TYPE_REGEX) String docType,

            @Schema(description = "Definiert die Anzahl Tage in denen die Dokumente in INPUT gespeichert bleiben.<br>" +
                "(optional) bei archiveStrategy CONFIRM, (mandatory) bei EVENT, NONE")
            @Min(1)
            @Max(200) // To avoid typo
            Integer retentionTimeDoc,

            @Schema(description = "Definiert die Anzahl Jahre in denen die Metadaten in INPUT gespeichert bleiben. Entspricht der Aufbewahrungsdauer der Dokumente in DALA. \n" +
                "(mandatory) bei archiveStrategy CONFIRM oder EVENT, (optional) bei NONE")
            @Min(1)
            @Max(20) // To avoid typo
            Integer retentionTimeMeta,

            @Schema(description = "Liste von IDs aus der Tabelle mime_type")
            Collection<@NotEmpty String> docMimeIds,

            @Schema(description = "Maximale Dateigrösse in MB. Die Dateigrösse wird auch durch die Anwendung begrenzt")
            @Min(value = 0)
            @Max(value = 100) // 100MB to avoid typo
            Integer maxDocFileSize,

            @Schema(description = "Es muss für jede Sprache (DE,FR,IT,EN) eine Beschreibung definiert werden")
            @NotNull
            @Size(min = 4, max = 4)
            @Valid
            Collection<DocTypeDescriptionDto> descriptions) {

        public static final String DOC_TYPE_REGEX = "^[a-z]{4,}$";

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record ArchiveDto(
            @Schema(description = "Name der Dokumentklasse von DALA, die für die Archivierung verwendet wird.")
            @NotEmpty
            String docClass) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Builder
    public record DocTypeDescriptionDto(
            @Schema(description = "Name des Dokumenttyps in der definierten Sprache (z.B. DE=Verschrottungsnachweis für Importbier)")
            @NotEmpty
            String name,

            @Schema(description = "Beschreibung des Dokumenttyps in der definierten Sprache")
            @NotEmpty
            String description,

            @NotNull
            @Schema(description = "Definiert die SprDocTypeNameRequestDtoache für die Werte")
            Language language) {
    }
}
