package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.in.query.GetFilesCountQuery;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetFileCountPort;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@TransactionalReadReplica
class GetFileCountHandler implements GetFilesCountQuery {

    private final GetFileCountPort getFilesCountPort;

    @Override
    public int getByCorrelationId(final String correlationId, final List<DocumentType> documentTypes) {
        return getFilesCountPort.getFileCount(correlationId, documentTypes);
    }
}
