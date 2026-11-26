package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Getter
enum PreziusSourceSystem {
    PREZIUS("prezius",
            RegisterSystemRequestDto.builder()
                                    .descriptions(
                    List.of(
                            new RegisterSystemRequestDto.SystemDescriptionDto(Language.DE, Constants.SYSTEM_NAME, Constants.SYSTEM_NAME),
                            new RegisterSystemRequestDto.SystemDescriptionDto(Language.FR, Constants.SYSTEM_NAME, Constants.SYSTEM_NAME),
                            new RegisterSystemRequestDto.SystemDescriptionDto(Language.EN, Constants.SYSTEM_NAME, Constants.SYSTEM_NAME),
                            new RegisterSystemRequestDto.SystemDescriptionDto(Language.IT, Constants.SYSTEM_NAME, Constants.SYSTEM_NAME)
                    ))
                                    .build()
    );


    private final String systemId;
    private final RegisterSystemRequestDto registerSystemRequestDto;

    private static class Constants {
        private static final String SYSTEM_NAME = "Prezius";
    }
}
