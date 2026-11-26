package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
class ResourceAuthorizationInfoMapService {

    private final PreziusAuthorizationService authorizationService;

    public static final String CERTIFICATE_RESOURCE = "certificate";
    private static final String DRAWING_RESOURCE = "drawing";
    private static final String DOCUMENT_RESOURCE = "document";
    private static final String INVOICE_RESOURCE = "invoice";
    private static final String REPORT_RESOURCE = "report";
    private static final String COMPLAINT_RESOURCE = "complaint";
    private static final String IMAGE_RESOURCE = "image";
    private static final String APPLICATION_RESOURCE = "application-document";
    private static final String REGISTRATION_RESOURCE = "registration-document";
    private static final String AUDIT_RESOURCE = "audit-document";
    private static final String AUDIT_REPORT_RESOURCE = "audit-report";

    public Map<String, AuthorizationInfo> getResourceAuthorizationInfoMap(final String operation) {
        return Map.ofEntries(
                Map.entry(CERTIFICATE_RESOURCE, authorizationService.generateAuthorizationInfo(CERTIFICATE_RESOURCE, operation)),
                Map.entry(DRAWING_RESOURCE, authorizationService.generateAuthorizationInfo(DRAWING_RESOURCE, operation)),
                Map.entry(DOCUMENT_RESOURCE, authorizationService.generateAuthorizationInfo(DOCUMENT_RESOURCE, operation)),
                Map.entry(COMPLAINT_RESOURCE, authorizationService.generateAuthorizationInfo(COMPLAINT_RESOURCE, operation)),
                Map.entry(IMAGE_RESOURCE, authorizationService.generateAuthorizationInfo(IMAGE_RESOURCE, operation)),
                Map.entry(REPORT_RESOURCE, authorizationService.generateAuthorizationInfo(REPORT_RESOURCE, operation)),
                Map.entry(INVOICE_RESOURCE, authorizationService.generateAuthorizationInfo(INVOICE_RESOURCE, operation)),
                Map.entry(APPLICATION_RESOURCE, authorizationService.generateAuthorizationInfo(APPLICATION_RESOURCE, operation)),
                Map.entry(REGISTRATION_RESOURCE, authorizationService.generateAuthorizationInfo(REGISTRATION_RESOURCE, operation)),
                Map.entry(AUDIT_RESOURCE, authorizationService.generateAuthorizationInfo(AUDIT_RESOURCE, operation)),
                Map.entry(AUDIT_REPORT_RESOURCE, authorizationService.generateAuthorizationInfo(AUDIT_REPORT_RESOURCE, operation))
        );
    }
}
