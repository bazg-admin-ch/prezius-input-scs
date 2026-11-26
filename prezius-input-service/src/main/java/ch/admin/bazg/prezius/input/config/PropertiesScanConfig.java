package ch.admin.bazg.prezius.input.config;

import ch.admin.bazg.prezius.input.InputServiceApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationPropertiesScan(basePackageClasses = InputServiceApplication.class)
class PropertiesScanConfig {
}