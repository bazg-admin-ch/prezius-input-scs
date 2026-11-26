package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import org.apache.commons.io.FileUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class TestFileUtils {

    public static String readResponseString(final String fileName) {
        return readFileString("response/" + fileName);
    }

    private static String readFileString(final String fileName) {
        try {
            final Resource resource = new ClassPathResource("rest-bodies/".concat(fileName));
            final File file = resource.getFile();
            return FileUtils.readFileToString(file, StandardCharsets.UTF_8);
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }
}
