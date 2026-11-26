package ch.admin.bazg.prezius.input.adapter.in.frontendconfig.configuration;

import ch.admin.bazg.prezius.input.api.ui.api.ConfigurationApi;
import ch.admin.bazg.prezius.input.api.ui.model.ConfigurationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
class ConfigurationRestController implements ConfigurationApi {
    private final FrontendConfigProperties frontendConfigProperties;
    private final DocumentUploadConfigurationMapper documentUploadConfigurationMapper;

    @Override
    public ResponseEntity<ConfigurationDTO> getConfiguration() {
        final ConfigurationDTO config = new ConfigurationDTO()
                .applicationUrl(frontendConfigProperties.getApplicationUrl().toString())
                .pamsEnvironment(frontendConfigProperties.getPamsEnvironment())
                .authority(frontendConfigProperties.getAuthority().toString())
                .redirectUrl(frontendConfigProperties.getRedirectUrl().toString())
                .clientId(frontendConfigProperties.getClientId())
                .mockPams(frontendConfigProperties.isMockPams())
                .tokenAwarePatterns(frontendConfigProperties.getTokenAwarePatterns())
                .documentUploadConfigurations(documentUploadConfigurationMapper.toDocumentUploadConfigurations());
        return ResponseEntity.ok(config);
    }
}
