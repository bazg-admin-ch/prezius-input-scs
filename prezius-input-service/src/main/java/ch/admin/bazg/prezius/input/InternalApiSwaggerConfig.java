package ch.admin.bazg.prezius.input;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InternalApiSwaggerConfig {
    @Bean
    GroupedOpenApi internalApi() {
        return GroupedOpenApi.builder()
                .group("- Prezius Input API")
                .pathsToMatch("/api/**", "/ui-api/**", "/public-api/**")
                .packagesToScan(this.getClass().getPackageName())
                .build();
    }
}
