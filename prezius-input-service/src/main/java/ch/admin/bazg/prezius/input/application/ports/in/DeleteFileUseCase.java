package ch.admin.bazg.prezius.input.application.ports.in;


import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;

import java.util.Map;
import java.util.UUID;

public interface DeleteFileUseCase {

    void process(UUID fileId, Map<String, AuthorizationInfo> resourceAuthorizationInfoMap);
}
