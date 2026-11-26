package ch.admin.bazg.prezius.input.adapter.in.rest.devops;

import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.RegistrationInput;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Parser for the two-column register export; validates the whole batch before creation starts. */
final class RegistrationBackfillCsv {

    private static final int MAX_BUSINESS_PARTNER_ID_LENGTH = 255;

    private RegistrationBackfillCsv() {}

    static List<RegistrationInput> parse(final InputStream stream) throws IOException {
        final String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(stream.readAllBytes())).toString();
        } catch (CharacterCodingException exception) {
            throw invalid(1, "File must be valid UTF-8.");
        }
        final List<CsvRow> rows = readRows(text.startsWith("\uFEFF") ? text.substring(1) : text);
        if (rows.isEmpty()) {
            throw invalid(1, "Expected header registrationId,businessPartnerId and at least one registration.");
        }
        final List<String> header = rows.getFirst().fields();
        if (header.size() != 2 || !Set.copyOf(header).equals(Set.of("registrationId", "businessPartnerId"))) {
            throw invalid(1, "Expected exactly the columns registrationId and businessPartnerId.");
        }
        if (rows.size() == 1) {
            throw invalid(1, "File must contain at least one registration after the header.");
        }
        final int registrationColumn = header.indexOf("registrationId");
        final int partnerColumn = header.indexOf("businessPartnerId");
        final List<RegistrationInput> registrations = new ArrayList<>();
        for (final CsvRow row : rows.subList(1, rows.size())) {
            if (row.fields().size() != 2) {
                throw invalid(row.line(), "Expected exactly two fields.");
            }
            final String id = row.fields().get(registrationColumn).strip();
            final UUID registrationId;
            try {
                registrationId = UUID.fromString(id);
                if (!registrationId.toString().equalsIgnoreCase(id)) {
                    throw new IllegalArgumentException();
                }
            } catch (IllegalArgumentException exception) {
                throw invalid(row.line(), "registrationId must be a UUID in canonical 8-4-4-4-12 format.");
            }
            final String partnerId = row.fields().get(partnerColumn).strip();
            if (partnerId.codePointCount(0, partnerId.length()) > MAX_BUSINESS_PARTNER_ID_LENGTH) {
                throw invalid(row.line(), "businessPartnerId must not exceed 255 characters.");
            }
            registrations.add(new RegistrationInput(registrationId, partnerId.isEmpty() ? null : partnerId));
        }
        return List.copyOf(registrations);
    }

    private static List<CsvRow> readRows(final String text) {
        final List<CsvRow> rows = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        final StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean quoteClosed = false;
        int line = 1;
        int rowStart = 1;
        for (int index = 0; index < text.length(); index++) {
            final char character = text.charAt(index);
            if (quoted) {
                if (character == '"') {
                    if (index + 1 < text.length() && text.charAt(index + 1) == '"') {
                        field.append('"');
                        index++;
                    } else {
                        quoted = false;
                        quoteClosed = true;
                    }
                } else {
                    field.append(character);
                    if (character == '\n' || (character == '\r' && (index + 1 == text.length() || text.charAt(index + 1) != '\n'))) {
                        line++;
                    }
                }
            } else if (character == ',' || character == '\r' || character == '\n') {
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
                if (character != ',') {
                    rows.add(new CsvRow(rowStart, List.copyOf(fields)));
                    fields = new ArrayList<>();
                    if (character == '\r' && index + 1 < text.length() && text.charAt(index + 1) == '\n') {
                        index++;
                    }
                    rowStart = ++line;
                }
            } else if (character == '"' && field.isEmpty() && !quoteClosed) {
                quoted = true;
            } else {
                if (character == '"' || quoteClosed) {
                    throw invalid(rowStart, "Unexpected character or quote outside a quoted field.");
                }
                field.append(character);
            }
        }
        if (quoted) {
            throw invalid(rowStart, "Unclosed quoted field.");
        }
        if (!fields.isEmpty() || !field.isEmpty() || quoteClosed) {
            fields.add(field.toString());
            rows.add(new CsvRow(rowStart, List.copyOf(fields)));
        }
        return rows;
    }

    private static IllegalArgumentException invalid(final int line, final String message) {
        return new IllegalArgumentException("CSV row " + line + ": " + message);
    }

    private record CsvRow(int line, List<String> fields) {}
}
