package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CharteraInputRegistrationAdapterTest {

    @Mock
    private CharteraInputRestApiAdapter charteraInputRestApiAdapter;

    private CharteraInputRegistrationAdapter adapterUnderTest;

    @BeforeEach
    void setUp() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        final var documentTypeDtoFactory = new PreziusDocumentTypeDtoFactory(messageSource);
        final var contextTypeDtoFactory = new PreziusContextTypeDtoFactory(messageSource);
        adapterUnderTest = new CharteraInputRegistrationAdapter(
                charteraInputRestApiAdapter, documentTypeDtoFactory, contextTypeDtoFactory);
    }

    @Test
    void registerDocTypes_registersAllDocTypes() {
        adapterUnderTest.registerAllDocTypes();

        final ArgumentCaptor<String> typeCaptor = ArgumentCaptor.forClass(String.class);
        verify(charteraInputRestApiAdapter, times(PreziusDocumentType.values().length)).registerDocType(typeCaptor.capture(), any(RegisterDocTypeRequestDto.class));
        final List<String> capturedTypes = typeCaptor.getAllValues();
        final List<String> expectedTypes = Arrays.stream(PreziusDocumentType.values())
                                                 .map(Enum::name)
                                                 .toList();

        assertThat(capturedTypes)
                .containsExactlyInAnyOrderElementsOf(expectedTypes);
    }

    @Test
    void registerDocTypes_registersDocTypeWithCorrectDescriptions() {
        adapterUnderTest.registerAllDocTypes();

        final ArgumentCaptor<RegisterDocTypeRequestDto> dtoCaptor = ArgumentCaptor.forClass(RegisterDocTypeRequestDto.class);
        verify(charteraInputRestApiAdapter, times(PreziusDocumentType.values().length))
                .registerDocType(any(String.class), dtoCaptor.capture());

        final RegisterDocTypeRequestDto plrgkDto = dtoCaptor.getAllValues().stream()
                .filter(dto -> "invoice".equals(dto.document().docType()))
                .findFirst().orElseThrow();

        assertThat(plrgkDto.document().descriptions()).hasSize(4);
        assertThat(plrgkDto.document().descriptions())
                .extracting(RegisterDocTypeRequestDto.DocTypeDescriptionDto::language)
                .containsExactly(Language.DE, Language.FR, Language.IT, Language.EN);
        assertThat(plrgkDto.document().descriptions())
                .allSatisfy(desc -> {
                    assertThat(desc.name()).isNotBlank();
                    assertThat(desc.description()).isNotBlank();
                });
        assertThat(plrgkDto.archive().docClass()).isEqualTo("PREZIUS_PLRGK");
    }

    @Test
    void registerContextTypes_registersAllContextTypes() {
        adapterUnderTest.registerAllContextTypes();

        final ArgumentCaptor<String> typeCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(charteraInputRestApiAdapter, times(PreziusContextType.values().length))
                .registerContextType(typeCaptor.capture(), any(RegisterContextTypeRequestDto.class));

        final List<String> capturedTypes = typeCaptor.getAllValues();
        final List<String> expectedTypes = Arrays.stream(PreziusContextType.values())
                                                 .map(Enum::name)
                                                 .toList();
        assertThat(capturedTypes)
                .containsExactlyInAnyOrderElementsOf(expectedTypes);
    }

    @Test
    void registerContextTypes_registersContextTypeWithCorrectDescriptions() {
        adapterUnderTest.registerAllContextTypes();

        final ArgumentCaptor<RegisterContextTypeRequestDto> dtoCaptor =
                ArgumentCaptor.forClass(RegisterContextTypeRequestDto.class);

        verify(charteraInputRestApiAdapter, times(PreziusContextType.values().length))
                .registerContextType(any(String.class), dtoCaptor.capture());

        final RegisterContextTypeRequestDto prampDto = dtoCaptor.getAllValues().getFirst();

        assertThat(prampDto.contextTypeNames()).hasSize(4);
        assertThat(prampDto.contextTypeNames())
                .extracting(RegisterContextTypeRequestDto.ContextTypeDescriptionDto::language)
                .containsExactly(Language.DE, Language.FR, Language.IT, Language.EN);
        assertThat(prampDto.archiveStrategy()).isEqualTo(ArchiveStrategy.CONFIRM);
    }

    @Test
    void registerSystem_registersSystemSuccessfully() {
        final RegisterSystemRequestDto expectedDto = PreziusSourceSystem.PREZIUS.getRegisterSystemRequestDto();

        adapterUnderTest.registerSystem();

        verify(charteraInputRestApiAdapter).registerSystem(expectedDto);
    }
}
