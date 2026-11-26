package ch.admin.bazg.prezius.input.adapter.in.rest.ui;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.authorization.PreziusAuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceAuthorizationInfoMapServiceTest {

    @Mock
    private PreziusAuthorizationService authorizationService;

    @InjectMocks
    private ResourceAuthorizationInfoMapService serviceUnderTest;

    @Test
    void getResourceAuthorizationInfoMap_whenCalled_thenReturnMapWithAllResources() {
        // Given
        final String operation = "read";
        final AuthorizationInfo certificateAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo drawingAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo documentAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo complaintAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo imageAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo reportAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo invoiceAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo applicationAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo registrationAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo auditAuth = AuthorizationInfo.createCanAccessAll();
        final AuthorizationInfo auditReportAuth = AuthorizationInfo.createCanAccessAll();

        when(authorizationService.generateAuthorizationInfo("certificate", operation)).thenReturn(certificateAuth);
        when(authorizationService.generateAuthorizationInfo("drawing", operation)).thenReturn(drawingAuth);
        when(authorizationService.generateAuthorizationInfo("document", operation)).thenReturn(documentAuth);
        when(authorizationService.generateAuthorizationInfo("complaint", operation)).thenReturn(complaintAuth);
        when(authorizationService.generateAuthorizationInfo("image", operation)).thenReturn(imageAuth);
        when(authorizationService.generateAuthorizationInfo("report", operation)).thenReturn(reportAuth);
        when(authorizationService.generateAuthorizationInfo("invoice", operation)).thenReturn(invoiceAuth);
        when(authorizationService.generateAuthorizationInfo("application-document", operation)).thenReturn(applicationAuth);
        when(authorizationService.generateAuthorizationInfo("registration-document", operation)).thenReturn(registrationAuth);
        when(authorizationService.generateAuthorizationInfo("audit-document", operation)).thenReturn(auditAuth);
        when(authorizationService.generateAuthorizationInfo("audit-report", operation)).thenReturn(auditReportAuth);

        // When
        final Map<String, AuthorizationInfo> result = serviceUnderTest.getResourceAuthorizationInfoMap(operation);

        // Then
        assertThat(result).hasSize(11);
        assertThat(result).containsEntry("certificate", certificateAuth);
        assertThat(result).containsEntry("drawing", drawingAuth);
        assertThat(result).containsEntry("document", documentAuth);
        assertThat(result).containsEntry("complaint", complaintAuth);
        assertThat(result).containsEntry("image", imageAuth);
        assertThat(result).containsEntry("report", reportAuth);
        assertThat(result).containsEntry("invoice", invoiceAuth);
        assertThat(result).containsEntry("application-document", applicationAuth);
        assertThat(result).containsEntry("registration-document", registrationAuth);
        assertThat(result).containsEntry("audit-document", auditAuth);
        assertThat(result).containsEntry("audit-report", auditReportAuth);

        verify(authorizationService).generateAuthorizationInfo("certificate", operation);
        verify(authorizationService).generateAuthorizationInfo("drawing", operation);
        verify(authorizationService).generateAuthorizationInfo("document", operation);
        verify(authorizationService).generateAuthorizationInfo("complaint", operation);
        verify(authorizationService).generateAuthorizationInfo("image", operation);
        verify(authorizationService).generateAuthorizationInfo("report", operation);
        verify(authorizationService).generateAuthorizationInfo("invoice", operation);
        verify(authorizationService).generateAuthorizationInfo("application-document", operation);
        verify(authorizationService).generateAuthorizationInfo("registration-document", operation);
        verify(authorizationService).generateAuthorizationInfo("audit-document", operation);
        verify(authorizationService).generateAuthorizationInfo("audit-report", operation);
    }
}
