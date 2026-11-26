package ch.admin.bazg.prezius.input.application.ports.in;

public interface DeleteContextAndDocumentsUseCase {
    void process(final String correlationId);
}
