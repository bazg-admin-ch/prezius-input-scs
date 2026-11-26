package ch.admin.bazg.prezius.input.domain;

import com.fasterxml.uuid.Generators;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Entity
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
public class File {

    public static final String DOCUMENT_NAME_REGEX = "^[\\w\\-\\s ]{1,200}\\.[a-zA-Z0-9]{1,10}$";

    @Id
    @Column(name = "id")
    private final UUID id = Generators.timeBasedEpochRandomGenerator().generate();

    @Column(name = "file_name")
    @NotEmpty
    @Pattern(regexp = DOCUMENT_NAME_REGEX)
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    @Setter(AccessLevel.PACKAGE)
    private Document document;

    public File(final String fileName, final Long fileSize, final Document document) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.document = document;
    }

    public static File createNew(final String fileName, final Long fileSize, final Document document) {
        return new File(fileName, fileSize, LocalDateTime.now(), document);
    }
}
