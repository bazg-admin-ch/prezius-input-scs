package ch.admin.bazg.prezius.input.adapter.out.s3;

import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.IOException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class AnalysisFilesS3AdapterIT extends ITBase {

    private final AnalysisFilesS3Adapter adapterUnderTest;

    @MockitoBean
    private S3Client s3Client;

    @Test
    void getObject_whenCalled_thenS3ClientIsCalledWithCorrectRequest() {
        final String expectedBucketName = "prezius";
        final String objectKey = "analysis/test-report/%s".formatted(UUID.randomUUID());
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(mock());

        adapterUnderTest.getObject(objectKey);

        final ArgumentCaptor<GetObjectRequest> getObjectRequestArgumentCaptor = ArgumentCaptor.captor();
        verify(s3Client).getObject(getObjectRequestArgumentCaptor.capture());
        assertThat(getObjectRequestArgumentCaptor.getValue().bucket()).isEqualTo(expectedBucketName);
        assertThat(getObjectRequestArgumentCaptor.getValue().key()).isEqualTo(objectKey);
    }

    @Test
    void getObject_whenS3ClientThrowException_thenCatchAndThrowSpecificException() throws IOException {
        final String objectKey = "analysis/test-report/%s".formatted(UUID.randomUUID());
        final ResponseInputStream inputStreamMock = mock();
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(inputStreamMock);
        doThrow(IOException.class).when(inputStreamMock).readAllBytes();
        assertThrows(PreziusCouldNotReadFileException.class, () -> adapterUnderTest.getObject(objectKey));
    }
}
