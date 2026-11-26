package ch.admin.bazg.prezius.input.testenvironment;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.testcontainers.containers.PostgreSQLContainer;

@SqlMergeMode(SqlMergeMode.MergeMode.OVERRIDE)
@Sql(statements = "TRUNCATE TABLE file, document CASCADE", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public abstract class PostgreSqlITBase extends ITBase {

    // One container for the cached Spring contexts in this test JVM; Ryuk cleans it up.
    private static final PostgreSQLContainer<?> DATABASE = new PostgreSQLContainer<>("postgres:17-alpine");

    static {
        DATABASE.start();
    }

    @DynamicPropertySource
    static void configurePostgres(final DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DATABASE::getJdbcUrl);
        registry.add("spring.datasource.username", DATABASE::getUsername);
        registry.add("spring.datasource.password", DATABASE::getPassword);
        registry.add("spring.datasource.driver-class-name", DATABASE::getDriverClassName);
        registry.add("spring.jpa.properties.hibernate.default_schema", () -> "public");
        registry.add("spring.flyway.schemas", () -> "public");
    }
}
