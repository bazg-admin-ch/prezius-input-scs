package ch.admin.bazg.prezius.input.application.ports.out.persistence;

import ch.admin.bazg.prezius.input.domain.Document;

import java.util.List;

public interface StoreDocumentPort {

    void storeAll(List<Document> documents);
}
