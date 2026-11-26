package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.exception.PreziusFileCouldNotBeProcessedException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UploadFileInputMapperTest {

    private final UploadFileInputMapper mapper = new UploadFileInputMapperImpl();

    @Test
    void toDto() {
        final MockMultipartFile mockFile = new MockMultipartFile("file", "filename.txt",
                                                                 "text/plain", "some xml".getBytes());
        final UUID documentId = UUID.randomUUID();
        final Map<String, AuthorizationInfo> authorizationInfoMap = Map.of(DocumentType.INVOICE.getRole(), AuthorizationInfo.createCanAccessAll());
        final var result = mapper.toInput(documentId, mockFile, authorizationInfoMap, true);

        assertEquals(result.fileName(), mockFile.getOriginalFilename());
        assertEquals(result.fileContent(), getFileContent(mockFile));
        assertEquals(result.fileSize(), mockFile.getSize());
        assertEquals(result.documentId(), documentId);
        assertEquals(result.resourceAuthorizationInfoMap(), authorizationInfoMap);
        assertTrue(result.publishForBusinessPartner());
    }

    @Test
    void toInput_whenPublishForBusinessPartnerIsMissing_thenDefaultToFalse() {
        final MockMultipartFile mockFile = new MockMultipartFile("file", "filename.txt",
                                                                 "text/plain", "some xml".getBytes());
        final Map<String, AuthorizationInfo> authorizationInfoMap = Map.of(DocumentType.INVOICE.getRole(), AuthorizationInfo.createCanAccessAll());

        final var result = mapper.toInput(UUID.randomUUID(), mockFile, authorizationInfoMap, null);

        assertFalse(result.publishForBusinessPartner());
    }

    @Test
    void toFileContent_shouldReturnBase64EncodedContent() throws IOException {
        final byte[] fileContent = "Test content".getBytes();
        final MultipartFile mockMultipartFile = mock();
        when(mockMultipartFile.getInputStream()).thenReturn(new ByteArrayInputStream(fileContent));

        final String result = UploadFileInputMapper.toFileContent(mockMultipartFile);

        final String expectedBase64 = Base64.getEncoder().encodeToString(fileContent);
        assertEquals(expectedBase64, result);
    }

    @Test
    void toFileContent_shouldThrowPreziusFileCouldNotBeProcessedException_onIOException() throws IOException {
        final MultipartFile mockMultipartFile = mock();
        when(mockMultipartFile.getInputStream()).thenThrow(new IOException("Simulated IO failure"));

        final PreziusFileCouldNotBeProcessedException exception = assertThrows(
                PreziusFileCouldNotBeProcessedException.class,
                () -> UploadFileInputMapper.toFileContent(mockMultipartFile)
                                                                        );

        assertTrue(exception.getMessage().contains("Failed to read and encode file"));
    }

    private String getFileContent(final MultipartFile multipartFile) {
        try (
                InputStream inputStream = multipartFile.getInputStream();
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()
        ) {
            byte[] buffer = new byte[8192]; // 8 KB buffer is usually sufficient
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
            return Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
        } catch (IOException e) {
            throw new PreziusFileCouldNotBeProcessedException("Failed to read and encode file", e);
        }
    }
}
