package ch.admin.bazg.prezius.input.application.ports.out.persistence;

import ch.admin.bazg.prezius.input.domain.File;

public interface StoreFilePort {
    void store(File file);
}
