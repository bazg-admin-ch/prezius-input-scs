package ch.admin.bazg.prezius.input.application.ports.out.persistence;

import ch.admin.bazg.prezius.input.domain.File;

public interface DeleteFilePort {
    void delete(File file);
}
