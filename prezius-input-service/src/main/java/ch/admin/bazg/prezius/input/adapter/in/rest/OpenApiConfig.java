package ch.admin.bazg.prezius.input.adapter.in.rest;

import ch.admin.bazg.prezius.input.InputServiceApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Input Service API"
        ),
        security = {@SecurityRequirement(name = "OIDC")}
)
@Configuration
class OpenApiConfig {

    @Bean
    GroupedOpenApi devopsApi() {
        return GroupedOpenApi.builder()
                .group("DevOps API")
                .pathsToMatch("/devops-api/**")
                .packagesToScan(InputServiceApplication.class.getPackageName())
                .build();
    }

    @Bean
    GroupedOpenApi testApi() {
        return GroupedOpenApi.builder()
                             .group("Test API")
                             .pathsToMatch("/test-api/**")
                             .packagesToScan(InputServiceApplication.class.getPackageName())
                             .build();
    }

    @Bean
    GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                             .group("Public API")
                             .pathsToMatch("/public-api/**")
                             .packagesToScan(InputServiceApplication.class.getPackageName())
                             .build();
    }


    @Bean
    GroupedOpenApi uiApiOld() {
        return GroupedOpenApi.builder()
                             .group("UI API Old")
                             .pathsToMatch("/api/ui/**")
                             .packagesToScan(InputServiceApplication.class.getPackageName())
                             .build();
    }

    @Bean
    GroupedOpenApi uiApi() {
        return GroupedOpenApi.builder()
                             .group("UI API")
                             .pathsToMatch("/ui-api/**")
                             .packagesToScan(InputServiceApplication.class.getPackageName())
                             .build();
    }

}
