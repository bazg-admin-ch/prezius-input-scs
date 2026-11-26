package ch.admin.bazg.prezius.input.application.ports.out.external;

import ch.admin.bazg.prezius.input.domain.Document;

import java.util.Optional;
import java.util.UUID;

public interface ProcessExternalDocumentsPort {

    void createContext(String contextTypeId, String correlationId, String businessPartnerId);
    void createDocument(Document document);
    void uploadFile(String correlationId, UUID documentId, UUID fileId, String businessPartnerId, String base64Content, String fileName);
    void deleteFile(String correlationId, UUID documentId, UUID fileId, String businessPartnerId);
    void deleteDocument(String correlationId, UUID documentId, String businessPartnerId);
    void confirmContext(String correlationId, String businessPartnerId);
    void deleteContext(String correlationId, String businessPartnerId);
    Optional<Output> downloadFile(String correlationId, UUID documentId, UUID fileId, String businessPartnerId);

    record Output(String contentType, String fileName, String fileContent) {}

}
