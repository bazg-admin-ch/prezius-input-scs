package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.config.FeatureFlags;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.togglz.core.context.FeatureContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetFeatureFlagsUiRestControllerIT extends ITBase {

    private static final String API_PATH = "/ui-api/features";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void whenAuthenticated_thenReturn200WithFeatureFlags() {
        final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                .create()
                .withUserRoles(SemanticApplicationRole.builder()
                                                      .system("prezius")
                                                      .resource("certificate")
                                                      .operation("read")
                                                      .build())
                .build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(API_PATH)
                                         .with(authentication(jeapAuthenticationToken)))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.PREZIUS_3_0").exists());
        });
    }

    @Nested
    class FeatureEnabled {
        @Test
        void whenFeatureFlagEnabled_thenReturnTrue() {
            FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
            final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                    .create()
                    .withUserRoles(SemanticApplicationRole.builder()
                                                          .system("prezius")
                                                          .resource("certificate")
                                                          .operation("read")
                                                          .build())
                    .build();

            assertDoesNotThrow(() -> {
                mockMvc.perform(get(API_PATH).accept(MediaType.APPLICATION_JSON)
                                             .with(authentication(jeapAuthenticationToken)))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.PREZIUS_3_0").value(true));
            });
        }
    }

    @Nested
    class FeatureDisabled {
        @Test
        void whenFeatureFlagDisabled_thenReturnFalse() {
            FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
            final JeapAuthenticationToken jeapAuthenticationToken = JeapAuthenticationTestTokenBuilder
                    .create()
                    .withUserRoles(SemanticApplicationRole.builder()
                                                          .system("prezius")
                                                          .resource("certificate")
                                                          .operation("read")
                                                          .build())
                    .build();

            assertDoesNotThrow(() -> {
                mockMvc.perform(get(API_PATH).accept(MediaType.APPLICATION_JSON)
                                             .with(authentication(jeapAuthenticationToken)))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.PREZIUS_3_0").value(false));
            });
        }
    }
}
