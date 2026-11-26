package ch.admin.bazg.prezius.input.adapter.out.s3;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("adapter.s3.analysis-files")
record AnalysisFilesS3Properties(
        @NotBlank String bucketName
) {}
