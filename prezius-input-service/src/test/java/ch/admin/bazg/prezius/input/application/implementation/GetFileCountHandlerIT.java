package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetFileCountHandlerIT extends ITBase {

    private final GetFileCountHandler handlerUnderTest;

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenFilesExist_thenReturnFileCount() {
        final var files = List.of(FileGenerator.generate(), FileGenerator.generate(), FileGenerator.generate());
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(files)));

        final int result = handlerUnderTest.getByCorrelationId(storedDocument.getCorrelationId(), List.of(storedDocument.getDocType()));

        assertThat(result).isEqualTo(files.size());
    }

    @Test
    void whenNoFilesExist_thenReturnFileCount() {
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of())));

        final int result = handlerUnderTest.getByCorrelationId(storedDocument.getCorrelationId(), List.of(storedDocument.getDocType()));

        assertThat(result).isZero();
    }

}