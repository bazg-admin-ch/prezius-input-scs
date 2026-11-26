package ch.admin.bazg.prezius.input.domain;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;
import java.util.function.Function;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FileGenerator {

    public static File generate() {
        return generate(null);
    }

    public static File generate(final Function<File.FileBuilder, File.FileBuilder> decorator) {
        final var file = File.createNew(
                UUID.randomUUID().toString().concat(".pdf"),
                1L,
                new DocumentGenerator().generate()
        );

        if (decorator != null) {
            return decorator.apply(file.toBuilder()).build();
        }
        return file;
    }

}
