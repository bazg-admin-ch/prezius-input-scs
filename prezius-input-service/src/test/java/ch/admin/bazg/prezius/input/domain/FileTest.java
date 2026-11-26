package ch.admin.bazg.prezius.input.domain;

import lombok.Cleanup;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class FileTest {

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void createExpertise() {
        final LocalDateTime fixedTimeNow = LocalDateTime.of(2021, 1, 1, 12, 0);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(fixedTimeNow);
        final var fileName = "file.txt";
        final long fileSize = 1000L;
        final var document = documentGenerator.generate();

        final var newFile = File.createNew(fileName, fileSize, document);

        assertThat(newFile.getId()).isNotNull();
        assertThat(newFile.getFileName()).isEqualTo(fileName);
        assertThat(newFile.getFileSize()).isEqualTo(fileSize);
        assertThat(newFile.getDocument()).isEqualTo(document);
        assertThat(newFile.getCreatedAt()).isEqualTo(fixedTimeNow);
    }

}