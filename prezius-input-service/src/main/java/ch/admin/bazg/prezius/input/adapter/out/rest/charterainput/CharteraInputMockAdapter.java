package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.external.RegisterExternalDocumentContextPort;
import ch.admin.bazg.prezius.input.domain.Document;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Profile(ProfileRegistry.CHARTERA_INPUT_MOCK)
@Service
@Slf4j
class CharteraInputMockAdapter implements ProcessExternalDocumentsPort, RegisterExternalDocumentContextPort {

    private static final String MOCK_IMAGE_RESOURCE_PATH = "mock/metallo_prezioso.png";
    private static final String MOCK_IMAGE_CONTENT_TYPE = "image/png";
    private static final String MOCK_IMAGE_FILE_NAME = "metallo_prezioso.png";

    @Override
    public void createContext(final String contextTypeId, final String correlationId, final String businessPartnerId) {
        log.info("Mocking context creation with correlation id '{}' and business partner id '{}'.", correlationId, businessPartnerId);
    }

    @Override
    public void createDocument(final Document document) {
        log.info("Mocking document creation or update with correlation id '{}' and business partner id '{}'.", document.getCorrelationId(), document.getBusinessPartnerId());
    }

    @Override
    public void uploadFile(final String correlationId, final UUID documentId, final UUID fileId, final String businessPartnerId,
                           final String base64Content, final String fileName) {
        log.info("Mocking file creation or update with correlation id '{}' and business partner id '{}'.", correlationId, businessPartnerId);
    }

    @Override
    public void deleteFile(final String correlationId, final UUID documentId, final UUID fileId, final String businessPartnerId) {
        log.info("Mocking file deletion correlation id '{}' and business partner id '{}'.", correlationId, businessPartnerId);
    }

    @Override
    public void deleteDocument(final String correlationId, final UUID documentId, final String businessPartnerId) {
        log.info("Mocking document deletion with correlation id '{}', document id '{}' and business partner id '{}'.", correlationId, documentId, businessPartnerId);
    }

    @Override
    public void confirmContext(final String correlationId, final String businessPartnerId) {
        log.info("Mocking context confirmation with correlation id '{}'.", correlationId);
    }

    @Override
    public void deleteContext(final String correlationId, final String businessPartnerId) {
        log.info("Mocking context deletion with correlation id '{}' and business partner id '{}'.", correlationId, businessPartnerId);
    }

    @Override
    public Optional<Output> downloadFile(final String correlationId, final UUID documentId, final UUID fileId, final String businessPartnerId) {
        log.info("Mocking file download with correlation id '{}' and business partner id '{}'.", correlationId, businessPartnerId);
        try {
            final byte[] imageBytes = new ClassPathResource(MOCK_IMAGE_RESOURCE_PATH).getInputStream().readAllBytes();
            final String base64Content = Base64.getEncoder().encodeToString(imageBytes);
            return Optional.of(new Output(MOCK_IMAGE_CONTENT_TYPE, MOCK_IMAGE_FILE_NAME, base64Content));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load mock image from " + MOCK_IMAGE_RESOURCE_PATH, e);
        }
    }

    @Override
    public void registerSystem() {
        log.info("Mocking system registration");
    }

    @Override
    public void registerAllDocTypes() {
        log.info("Mocking doc type registration for all doc type ids");
    }

    @Override
    public void registerAllContextTypes() {
        log.info("Mocking context type registration for all context type ids");
    }
}

