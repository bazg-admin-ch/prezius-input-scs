package ch.admin.bazg.prezius.input.application.ports.in;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

@Validated
public interface LockDocumentsUseCase {

    void process(@NotNull String correlationId);

}
