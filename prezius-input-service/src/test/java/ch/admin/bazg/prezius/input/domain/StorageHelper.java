package ch.admin.bazg.prezius.input.domain;

import ch.admin.bazg.prezius.input.adapter.out.jpa.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class StorageHelper {

    private final DocumentRepository documentRepository;

    @Transactional
    public Document store(final Document document) {
        if (document == null) {
            return null;
        }

        if (!document.getFiles().isEmpty()) {
            document.getFiles().forEach(file -> file.setDocument(document));
        }

        return this.documentRepository.save(document);
    }
}

