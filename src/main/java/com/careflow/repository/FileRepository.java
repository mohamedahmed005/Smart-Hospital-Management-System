package com.careflow.repository;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class FileRepository<T, ID> implements Repository<T, ID> {
    protected Path filePath;
    protected Map<ID, T> cache;

    protected FileRepository(Path filePath) {
        this.filePath = filePath;
        this.cache = new LinkedHashMap<>();
    }

    @Override
    public void save(T entity) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public Optional<T> findById(ID id) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public List<T> findAll() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public void deleteById(ID id) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    @Override
    public boolean existsById(ID id) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    protected abstract ID extractId(T entity);

    protected void loadFromFile() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    protected void saveAtomically() {
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    protected void deleteTempFileIfExists(Path tempPath) {
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}
