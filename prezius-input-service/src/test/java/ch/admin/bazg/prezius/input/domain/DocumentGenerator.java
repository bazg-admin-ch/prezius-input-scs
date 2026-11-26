package ch.admin.bazg.prezius.input.domain;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;

import java.util.UUID;
import java.util.function.Function;

public class DocumentGenerator {

    public Document generate() {
        return this.generate(null);
    }

    public Document generate(final Function<Document.DocumentBuilder, Document.DocumentBuilder> decorator) {
        final var document = Document.createNew(
                UUID.randomUUID().toString(),
                "12345",
                null,
                ControlOffice.BIEC,
                DocumentType.MATERIAL_CERTIFICATE,
                DocumentSource.HALLMARKING_POSITION
        );

        if (decorator != null) {
                final var decoratedDocument = decorator.apply(document.toBuilder()).build();
                if (!decoratedDocument.getFiles().isEmpty()) {
                    decoratedDocument.getFiles().forEach(file -> file.setDocument(decoratedDocument));
                }
                return decoratedDocument;
        }
        return document;
    }

}
