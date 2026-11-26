package ch.admin.bazg.prezius.input.adapter.in.applicationevent;

import ch.admin.bazg.prezius.input.application.ports.out.external.RegisterExternalDocumentContextPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ApplicationStartupEventAdapter {

    private final RegisterExternalDocumentContextPort registerExternalDocumentContextPort;

    @EventListener(ApplicationReadyEvent.class)
    public void register() {
        registerExternalDocumentContextPort.registerSystem();
        registerExternalDocumentContextPort.registerAllContextTypes();
        registerExternalDocumentContextPort.registerAllDocTypes();
    }
}