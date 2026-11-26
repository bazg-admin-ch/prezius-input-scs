package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
enum PreziusContextType {
    PRAMP(ArchiveStrategy.CONFIRM),
    PRBMP(ArchiveStrategy.CONFIRM),
    PRDMP(ArchiveStrategy.CONFIRM),
    PRVEP(ArchiveStrategy.CONFIRM),
    PRANP(ArchiveStrategy.CONFIRM);

    private final ArchiveStrategy archiveStrategy;

}
