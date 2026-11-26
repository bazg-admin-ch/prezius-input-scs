package ch.admin.bazg.prezius.input.application.implementation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class UploadFileHandlerTest {

    @ParameterizedTest
    @CsvSource({
            "my-valid_file name.pdf, my-valid_file name.pdf",
            "my(file).pdf, myfile.pdf",
            "report (2024).pdf, report 2024.pdf",
            "Akte_Müller.pdf, Akte_Mller.pdf",
            "file[1].txt, file1.txt",
            "file.txt, file.txt",
            "().pdf, file.pdf",
            "report.pd!f, report.pdf"
    })
    void sanitizeFileName_shouldRemoveInvalidCharactersAndHandleEdgeCases(
            final String input, final String expected) {
        assertThat(UploadFileHandler.sanitizeFileName(input)).isEqualTo(expected);
    }

    @Test
    void sanitizeFileName_whenFileNameIsNull_thenReturnNull() {
        assertThat(UploadFileHandler.sanitizeFileName(null)).isNull();
    }

    @Test
    void sanitizeFileName_whenFileNameIsEmpty_thenReturnEmpty() {
        assertThat(UploadFileHandler.sanitizeFileName("")).isEmpty();
    }

    @Test
    void sanitizeFileName_whenFileNameHasNoExtension_thenSanitizeWholeString() {
        assertThat(UploadFileHandler.sanitizeFileName("my(file)")).isEqualTo("myfile");
    }

    @Test
    void sanitizeFileName_whenNamePartExceeds200Chars_thenTruncateTo200() {
        final String longName = "a".repeat(250);
        final String result = UploadFileHandler.sanitizeFileName(longName + ".pdf");
        assertThat(result).isEqualTo("a".repeat(200) + ".pdf");
    }

    @Test
    void sanitizeFileName_whenExtensionExceeds10Chars_thenTruncateTo10() {
        final String result = UploadFileHandler.sanitizeFileName("report.abcdefghijk");
        assertThat(result).isEqualTo("report.abcdefghij");
    }

}
