package ch.admin.bazg.prezius.input.application.ports.in;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;

import java.util.Map;
import java.util.UUID;

public interface DownloadFileUseCase {

     Output process(UUID fileId, Map<String, AuthorizationInfo> resourceAuthorizationInfoMap, boolean canAccessAll);

     record Output(String contentType, String fileName, String fileContent) {}
}
