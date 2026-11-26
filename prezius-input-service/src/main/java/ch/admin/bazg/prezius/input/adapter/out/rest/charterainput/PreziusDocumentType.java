package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * The DocTypeId for the input system.
 */
@RequiredArgsConstructor
@Getter
public enum PreziusDocumentType {
    PLRGK("invoice", List.of("PDF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_PLRGK"),
    APEAN("report", List.of("PDF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_APEAN"),
    APEBP("complaint", List.of("PDF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_APEBP"),
    APEQB("image", List.of("PNG", "BMP", "JPG", "TIFF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_APEQB"),
    APGMZ("certificate", List.of("PDF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_APGMZ"),
    APGPZ("drawing", List.of("PDF", "DXF", "XML"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_APGPZ"),
    APGZD("document", List.of("PDF", "XML"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_APGZD"),
    ANPBB("report", List.of("PDF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_ANPBB"),
    ANPBK("report", List.of("PDF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_META_IN_YEARS,
            "PREZIUS_ANPBB"),
    MBGDB("applicationdocument", List.of("PDF", "DXF", "XML", "LAS", "JPG", "PNG", "TIFF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.RETENTION_TIME_META_5_YEARS,
            "PREZIUS_MBGDB"),
    MBAAB("registrationdocument", List.of("PDF", "DXF", "XML", "LAS", "JPG", "PNG", "TIFF"),
            PreziusDocumentConstants.DEFAULT_MAX_DOC_FILE_SIZE_IN_MB,
            PreziusDocumentConstants.DEFAULT_RETENTION_TIME_DOC_IN_DAYS,
            PreziusDocumentConstants.RETENTION_TIME_META_5_YEARS,
            "PREZIUS_MBAAB");

    private final String docType;
    private final List<String> docMimeIds;
    private final int maxDocFileSize;
    private final Integer retentionTimeDoc;
    private final Integer retentionTimeMeta;
    private final String archiveDocClass;

    public static PreziusDocumentType fromCode(final String code) {
        return PreziusDocumentType.valueOf(code);
    }

}
