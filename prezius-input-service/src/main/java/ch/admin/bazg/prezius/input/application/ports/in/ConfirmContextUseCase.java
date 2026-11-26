package ch.admin.bazg.prezius.input.application.ports.in;

import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public interface ConfirmContextUseCase {

    void process(@NotBlank String correlationId);

}
