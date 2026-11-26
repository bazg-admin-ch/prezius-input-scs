package ch.admin.bazg.prezius.input.adapter.out.s3;

class PreziusCouldNotReadFileException extends RuntimeException {

    private static final String MESSAGE = "Could not read file with objectKey %s";

    public PreziusCouldNotReadFileException(final String objectKey, final Throwable cause) {
        super(MESSAGE.formatted(objectKey, cause));
    }
}
