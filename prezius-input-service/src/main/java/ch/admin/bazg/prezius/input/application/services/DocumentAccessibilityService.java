package ch.admin.bazg.prezius.input.application.services;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Tenant;
import ch.admin.bazg.prezius.input.domain.Document;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class DocumentAccessibilityService {

    public void validateAccessToDocumentForDocumentType(final Document retrievedDocument,
                                                        final Map<String, AuthorizationInfo> resourceAuthorizationInfoMap) {
        final AuthorizationInfo authorizationInfo = resourceAuthorizationInfoMap.getOrDefault(
                retrievedDocument.getDocType().getRole(),
                new AuthorizationInfo(false, List.of(), List.of()));

        validatedAccessibility(retrievedDocument, authorizationInfo);
    }

    public void validatedAccessibility(final Document retrievedDocument, final AuthorizationInfo authorizationInfo) {
        if (!isAccessible(retrievedDocument, authorizationInfo)) {
            throw new AccessDeniedException("Authenticated user is not allowed to access document");
        }
    }

    public boolean isAccessible(final Document retrievedDocument, final AuthorizationInfo authorizationInfo) {
        final Tenant tenant = Optional.ofNullable(retrievedDocument)
                                      .map(Document::getControlOffice)
                                      .map(ControlOffice::getTenant)
                                      .orElse(null);
        final String businessPartnerId = Optional.ofNullable(retrievedDocument)
                                                 .map(Document::getBusinessPartnerId)
                                                 .orElse("");
        final String intermediaryBusinessPartnerId = Optional.ofNullable(retrievedDocument)
                                                             .map(Document::getIntermediaryBusinessPartnerId)
                                                             .orElse("");
        return authorizationInfo.isAllowedToAccess(tenant, businessPartnerId, intermediaryBusinessPartnerId);
    }
}

