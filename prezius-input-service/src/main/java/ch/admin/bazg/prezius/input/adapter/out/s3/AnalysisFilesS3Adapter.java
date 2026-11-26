package ch.admin.bazg.prezius.input.adapter.out.s3;

import ch.admin.bazg.prezius.input.application.ports.out.files.GetObjectPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.IOException;

@Component
@RequiredArgsConstructor
class AnalysisFilesS3Adapter implements GetObjectPort {

    private final S3Client s3Client;
    private final AnalysisFilesS3Properties analysisFilesS3Properties;

    @Override
    public byte[] getObject(final String objectKey) {
        final var getObjectRequest = GetObjectRequest.builder()
                                                     .bucket(analysisFilesS3Properties.bucketName())
                                                     .key(objectKey)
                                                     .build();
        try (final var analysisResultInputStream = s3Client.getObject(getObjectRequest)) {
            return analysisResultInputStream.readAllBytes();
        } catch (IOException ioException) {
            throw new PreziusCouldNotReadFileException(objectKey, ioException);
        }
    }
}
