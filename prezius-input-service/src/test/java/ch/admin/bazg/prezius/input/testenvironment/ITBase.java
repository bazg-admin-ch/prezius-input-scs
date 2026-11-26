package ch.admin.bazg.prezius.input.testenvironment;

import ch.admin.bazg.prezius.input.adapter.out.jpa.DocumentRepository;
import ch.admin.bazg.prezius.input.adapter.out.jpa.FileRepository;
import ch.admin.bazg.prezius.input.adapter.out.rest.charterainput.ProfileRegistry;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.StorageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_JOB_SCHEDULERS;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.TEST;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JEAPRESTCLIENT, MOCK_JOB_SCHEDULERS, ProfileRegistry.CHARTERA_INPUT_MOCK})
@SpringBootTest(classes = ITMockConfiguration.class)
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public abstract class ITBase {

    @Autowired
    protected DocumentRepository documentRepository;
    @Autowired
    protected FileRepository fileRepository;
    @Autowired
    protected StorageHelper storageHelper;

    protected DocumentGenerator documentGenerator = new DocumentGenerator();
}
