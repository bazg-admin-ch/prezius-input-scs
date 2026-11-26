package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.input.api.ui.api.ServiceUrlApi;
import ch.admin.bazg.prezius.input.api.ui.model.ServiceUrlsResponseDto;
import ch.admin.bazg.prezius.input.config.PreziusServicesUrlProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class GetServiceUrlsUiRestController implements ServiceUrlApi {

    private final PreziusServicesUrlProperties preziusServicesUrlProperties;

    @Override
    public ResponseEntity<ServiceUrlsResponseDto> getServiceUrls() {
        final ServiceUrlsResponseDto dto = ServiceUrlsResponseDto.builder()
                                                                   .preziusAnalysisServiceBaseUrl(preziusServicesUrlProperties.analysisServiceRootUrl().toString())
                                                                   .preziusBillingServiceBaseUrl(preziusServicesUrlProperties.billingServiceRootUrl().toString())
                                                                   .preziusReportingServiceBaseUrl(preziusServicesUrlProperties.reportingServiceRootUrl().toString())
                                                                   .preziusApplicationServiceBaseUrl(preziusServicesUrlProperties.applicationServiceRootUrl().toString())
                                                                   .preziusMatchmakingServiceBaseUrl(preziusServicesUrlProperties.matchmakingServiceRootUrl().toString())
                                                                   .preziusRegisterServiceBaseUrl(preziusServicesUrlProperties.registerServiceRootUrl().toString())
                                                                   .preziusOrderServiceBaseUrl(preziusServicesUrlProperties.orderServiceRootUrl().toString())
                                                                   .preziusAuditServiceBaseUrl(preziusServicesUrlProperties.auditServiceRootUrl().toString())
                                                                   .build();
        return ResponseEntity.ok(dto);
    }
}
