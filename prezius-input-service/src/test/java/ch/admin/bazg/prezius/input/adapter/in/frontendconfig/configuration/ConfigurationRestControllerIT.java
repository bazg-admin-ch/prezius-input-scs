package ch.admin.bazg.prezius.input.adapter.in.frontendconfig.configuration;

import ch.admin.bazg.prezius.input.adapter.in.rest.ui.TestFileUtils;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class ConfigurationRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void whenConfigurationRequested_thenReturnCompleteConfigurationIncludingRegistrationUploads() throws Exception {
        mockMvc.perform(get("/api/configuration"))
                .andExpect(status().isOk())
                .andExpect(content().json(TestFileUtils.readResponseString("upload_configuration.json"), JsonCompareMode.STRICT));
    }
}
