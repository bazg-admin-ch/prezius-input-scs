
package ch.admin.bazg.prezius.input.adapter.in.applicationevent;

import ch.admin.bazg.prezius.input.application.ports.out.external.RegisterExternalDocumentContextPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ApplicationStartupEventAdapterTest {

    @Mock
    private RegisterExternalDocumentContextPort registerExternalDocumentContextPort;

    @InjectMocks
    private ApplicationStartupEventAdapter applicationStartupEventAdapter;

    @Test
    void register_callsAllRegistrationMethods() {
        applicationStartupEventAdapter.register();

        verify(registerExternalDocumentContextPort).registerSystem();
        verify(registerExternalDocumentContextPort).registerAllContextTypes();
        verify(registerExternalDocumentContextPort).registerAllDocTypes();
    }
}
