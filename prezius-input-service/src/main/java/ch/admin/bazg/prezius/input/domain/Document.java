package ch.admin.bazg.prezius.input.domain;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Table(name = "document")
public class Document {

    @Id
    @Column(name = "id")
    private final UUID id = UUID.randomUUID();


    @Column(name = "doc_type")
    @Enumerated(EnumType.STRING)
    private DocumentType docType;

    @Column(name = "document_source")
    @Enumerated(EnumType.STRING)
    private DocumentSource documentSource;

    @Column(name = "business_partner_id")
    private String businessPartnerId;

    @Column(name = "intermediary_business_partner_id")
    private String intermediaryBusinessPartnerId;

    @Column(name = "control_office")
    @Enumerated(EnumType.STRING)
    private ControlOffice controlOffice;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "locked", nullable = false)
    private boolean locked;

    @Column(name = "display_order")
    private Integer displayOrder;

    @OneToMany(
            mappedBy = "document",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    private List<File> files = new ArrayList<>();

    public static Document createNew(final String correlationId,
                                     final String businessPartnerId,
                                     final String intermediaryBusinessPartnerId,
                                     final ControlOffice controlOffice,
                                     final DocumentType documentType,
                                     final DocumentSource documentSource) {
        return new Document(
                documentType,
                documentSource,
                businessPartnerId,
                intermediaryBusinessPartnerId,
                controlOffice,
                correlationId,
                false,
                documentType.getDisplayOrder(),
                List.of()
        );
    }

    public void lock() {
        this.locked = true;
    }

    public void unlock() {
        this.locked = false;
    }
}
