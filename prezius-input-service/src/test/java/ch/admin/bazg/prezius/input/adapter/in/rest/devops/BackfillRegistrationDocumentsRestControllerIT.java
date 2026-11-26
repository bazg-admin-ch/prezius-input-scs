package ch.admin.bazg.prezius.input.adapter.in.rest.devops;

import ch.admin.bazg.prezius.input.adapter.in.rest.ui.TestFileUtils;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Input;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.RegistrationInput;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Result;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Status;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class BackfillRegistrationDocumentsRestControllerIT extends ITBase {

    private static final String PATH = "/devops-api/backfill-registration-documents";
    private static final UUID REGISTRATION_ID = UUID.fromString("5a9420d6-394d-4efb-bab0-6aa69260cf09");
    private static final UUID SECOND_REGISTRATION_ID = UUID.fromString("8fe73b35-e1bf-48c3-ab3a-f738f2890500");
    private static final String HEADER = "registrationId,businessPartnerId\n";
    private static final String CSV = HEADER + REGISTRATION_ID + ",partner-12345\n";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private BackfillRegistrationDocumentsUseCase backfillRegistrationDocumentsUseCase;

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void whenRetryRoleUploadsCsv_thenReturnCompleteOutcomeAndDelegateInput(final boolean dryRun) throws Exception {
        when(backfillRegistrationDocumentsUseCase.process(any()))
                .thenReturn(List.of(new Result(REGISTRATION_ID, dryRun ? Status.WOULD_CREATE : Status.CREATED, null)));

        mockMvc.perform(multipart(PATH).file(csvFile(CSV)).param("dryRun", Boolean.toString(dryRun))
                        .with(authentication(retryToken())))
                .andExpect(status().isOk())
                .andExpect(content().json(TestFileUtils.readResponseString(dryRun
                        ? "backfill_registration_documents.json" : "backfill_registration_documents_created.json"), JsonCompareMode.STRICT));

        verify(backfillRegistrationDocumentsUseCase).process(new Input(List.of(new RegistrationInput(REGISTRATION_ID, "partner-12345")), dryRun));
    }

    @Test
    void whenCsvContainsLegacyRegistrationWithoutPartner_thenDelegateNullPartner() throws Exception {
        when(backfillRegistrationDocumentsUseCase.process(any())).thenReturn(List.of());

        mockMvc.perform(multipart(PATH).file(csvFile(HEADER + REGISTRATION_ID + ",\n"))
                        .param("dryRun", "false").with(authentication(retryToken())))
                .andExpect(status().isOk());

        verify(backfillRegistrationDocumentsUseCase).process(new Input(List.of(new RegistrationInput(REGISTRATION_ID, null)), false));
    }

    @Test
    void whenQuotedCsvWithBomAndCrLf_thenParseAllRecordsBeforeDelegation() throws Exception {
        final String csv = "\uFEFF\"businessPartnerId\",\"registrationId\"\r\n"
                + "\"partenaire-é,\"\"123\"\"\",\"" + REGISTRATION_ID + "\"\r\n"
                + "\"\",\"" + SECOND_REGISTRATION_ID + "\"\r\n";
        when(backfillRegistrationDocumentsUseCase.process(any())).thenReturn(List.of());

        mockMvc.perform(multipart(PATH).file(csvFile(csv)).param("dryRun", "true").with(authentication(retryToken())))
                .andExpect(status().isOk());

        verify(backfillRegistrationDocumentsUseCase).process(new Input(List.of(
                new RegistrationInput(REGISTRATION_ID, "partenaire-é,\"123\""),
                new RegistrationInput(SECOND_REGISTRATION_ID, null)), true));
    }

    @Test
    void whenUnrelatedRole_thenRejectWithoutProcessing() throws Exception {
        final var token = JeapAuthenticationTestTokenBuilder.create().withUserRoles(
                SemanticApplicationRole.builder().system("prezius").resource("registration-document").operation("read").build()).build();

        mockMvc.perform(multipart(PATH).file(csvFile(CSV)).param("dryRun", "true").with(authentication(token)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    @Test
    void whenUnauthenticated_thenRejectWithoutProcessing() throws Exception {
        mockMvc.perform(multipart(PATH).file(csvFile(CSV)).param("dryRun", "true"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    @ParameterizedTest
    @CsvSource({
            "'', 1",
            "'registrationId,businessPartnerId', 1",
            "'registrationId,wrongHeader', 1",
            "'registrationId,registrationId', 1",
            "'registrationId,businessPartnerId,extra', 1"
    })
    void whenInvalidCsvHeaderOrNoData_thenRejectBeforeProcessing(final String csv, final int row) throws Exception {
        mockMvc.perform(multipart(PATH).file(csvFile(csv)).param("dryRun", "false").with(authentication(retryToken())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(startsWith("CSV row " + row + ":")));

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "not-a-uuid,partner",
            ",partner",
            "1-1-1-1-1,partner",
            "8fe73b35-e1bf-48c3-ab3a-f738f2890500",
            "8fe73b35-e1bf-48c3-ab3a-f738f2890500,partner,extra",
            "\"8fe73b35-e1bf-48c3-ab3a-f738f2890500,partner",
            "8fe73b35-e1bf-48c3-ab3a-f738f2890500,part\"ner",
            "\"8fe73b35-e1bf-48c3-ab3a-f738f2890500\"oops,partner"
    })
    void whenInvalidRowFollowsValidRow_thenRejectWholeBatchWithRowNumber(final String invalidRow) throws Exception {
        mockMvc.perform(multipart(PATH).file(csvFile(CSV + invalidRow)).param("dryRun", "false").with(authentication(retryToken())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(startsWith("CSV row 3:")));

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    @Test
    void whenPartnerIdFitsDatabaseCapacity_thenDelegateWholeValue() throws Exception {
        final String partnerId = "😀".repeat(255);
        when(backfillRegistrationDocumentsUseCase.process(any())).thenReturn(List.of());

        mockMvc.perform(multipart(PATH).file(csvFile(HEADER + REGISTRATION_ID + "," + partnerId))
                        .param("dryRun", "false").with(authentication(retryToken())))
                .andExpect(status().isOk());

        verify(backfillRegistrationDocumentsUseCase).process(new Input(List.of(new RegistrationInput(REGISTRATION_ID, partnerId)), false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"x", "é", "😀"})
    void whenPartnerIdExceedsCapacityAfterValidRow_thenRejectEntireBatchBeforeProcessing(final String character) throws Exception {
        final String csv = CSV + SECOND_REGISTRATION_ID + "," + character.repeat(256);

        mockMvc.perform(multipart(PATH).file(csvFile(csv)).param("dryRun", "false").with(authentication(retryToken())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(startsWith("CSV row 3:")));

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    @Test
    void whenFileIsNotUtf8_thenRejectBeforeProcessing() throws Exception {
        final var file = new MockMultipartFile("file", "registrations.csv", "text/csv", new byte[]{(byte) 0xC3, 0x28});

        mockMvc.perform(multipart(PATH).file(file).param("dryRun", "false").with(authentication(retryToken())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(startsWith("CSV row 1:")));

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    @Test
    void whenDryRunOmitted_thenRejectWithoutProcessing() throws Exception {
        mockMvc.perform(multipart(PATH).file(csvFile(CSV)).with(authentication(retryToken())))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    @Test
    void whenFileOmitted_thenRejectWithoutProcessing() throws Exception {
        mockMvc.perform(multipart(PATH).param("dryRun", "true").with(authentication(retryToken())))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(backfillRegistrationDocumentsUseCase);
    }

    private static MockMultipartFile csvFile(final String csv) {
        return new MockMultipartFile("file", "registrations.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
    }

    private static JeapAuthenticationToken retryToken() {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(
                SemanticApplicationRole.builder().system("prezius").resource("errorhandling").operation("retry").build()).build();
    }
}
