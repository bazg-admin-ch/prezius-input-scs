package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

class PreziusDocumentConstants {
    private PreziusDocumentConstants() {
        throw new IllegalStateException("PreziusDocumentsConstants must not be instantiated");
    }

    public static final int DEFAULT_MAX_DOC_FILE_SIZE_IN_MB = 20;
    public static final Integer DEFAULT_RETENTION_TIME_DOC_IN_DAYS = 90;
    public static final Integer DEFAULT_RETENTION_TIME_META_IN_YEARS = 10;
    public static final Integer RETENTION_TIME_META_5_YEARS = 5;
}
