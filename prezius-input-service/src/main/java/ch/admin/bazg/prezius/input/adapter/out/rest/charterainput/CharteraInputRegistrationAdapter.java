package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import ch.admin.bazg.prezius.input.application.ports.out.external.RegisterExternalDocumentContextPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

@Profile("!" + ProfileRegistry.CHARTERA_INPUT_MOCK)
@Component
@RequiredArgsConstructor
@Slf4j
class CharteraInputRegistrationAdapter implements RegisterExternalDocumentContextPort {

    private final CharteraInputRestApiAdapter charteraInputRestApiAdapter;
    private final PreziusDocumentTypeDtoFactory documentTypeDtoFactory;
    private final PreziusContextTypeDtoFactory contextTypeDtoFactory;

    @Override
    public void registerSystem() {
        final RegisterSystemRequestDto registerSystemRequestDto = PreziusSourceSystem.PREZIUS.getRegisterSystemRequestDto();
        try {
            charteraInputRestApiAdapter.registerSystem(registerSystemRequestDto);
            log.info("Created system '{}' in input system.", PreziusSourceSystem.PREZIUS.getSystemId());
        } catch (final Exception e) {
            log.error("Cannot create missing system '" + PreziusSourceSystem.PREZIUS.getSystemId() + "' in input system.", e);
        }
    }

    @Override
    public void registerAllDocTypes() {
        Stream.of(PreziusDocumentType.values())
                .forEach(this::registerDocType);
    }

    private void registerDocType(final PreziusDocumentType documentType) {
        final RegisterDocTypeRequestDto docTypeRegistrationDto = documentTypeDtoFactory.createDto(documentType);
        try {
            charteraInputRestApiAdapter.registerDocType(documentType.name(), docTypeRegistrationDto);
            log.info("Created document type '{}' in input system.", documentType.name());
        } catch (final Exception e) {
            log.error("Cannot create missing document type '" + documentType.name() + "' in input system.", e);
        }
    }

    @Override
    public void registerAllContextTypes() {
        Stream.of(PreziusContextType.values())
              .forEach(this::registerContextType);
    }

    private void registerContextType(final PreziusContextType contextType) {
        final RegisterContextTypeRequestDto registerContextTypeRequestDto = contextTypeDtoFactory.createDto(contextType);
        try {
            charteraInputRestApiAdapter.registerContextType(contextType.name(), registerContextTypeRequestDto);
            log.info("Created context type '{}' in input system.", contextType.name());
        } catch (final Exception e) {
            log.error("Cannot create missing context type '" + contextType.name() + "' in input system.", e);
        }
    }


}
