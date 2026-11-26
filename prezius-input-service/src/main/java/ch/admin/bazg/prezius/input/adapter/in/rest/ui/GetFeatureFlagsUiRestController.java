package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.api.ui.api.FeatureFlagsApi;
import ch.admin.bazg.prezius.input.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.togglz.core.Feature;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Slf4j
class GetFeatureFlagsUiRestController implements FeatureFlagsApi {

    @Override
    public ResponseEntity<Map<String, Boolean>> getFeatures() {
        final Map<String, Boolean> featureFlags = Arrays.stream(FeatureFlags.values())
                .collect(Collectors.toMap(
                        Enum::name,
                        Feature::isActive
                ));

        log.debug("Returning feature flags: {}", featureFlags);
        return ResponseEntity.ok(featureFlags);
    }
}
