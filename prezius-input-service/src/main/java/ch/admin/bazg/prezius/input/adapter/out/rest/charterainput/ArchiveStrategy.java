package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

enum ArchiveStrategy {
    CONFIRM, // Dokumente werden bei der Bestätigung durch das Gegenüber archiviert
    COMMAND, // Dokument Archvierung und Löschung wird per Commands aus Quellsystem gesteuert
    NONE     // INPUT archiviert die Dokumente nicht - es muss keine documentClass geliefert werden
}
