package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("adapter.chartera-input")
record CharteraInputRestProperties(
        @NotBlank String clientId,
        @NotBlank @URL(regexp = ".*[^/]") String apiUrl
) {}