package com.careflow.repository;

import com.careflow.exception.*;
import com.google.gson.*;
import com.google.gson.reflect.*;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;

public abstract class FileRepository<T, ID> implements Repository<T, ID> {
    protected final Path filePath;
    protected final Class<T> entityClass;
    protected final Map<ID, T> cache;
    private final Gson gson;
    private final Type listType;

    protected FileRepository(Path filePath) {
        this(filePath, null);
    }

    protected FileRepository(Path filePath, Class<T> entityClass) {
        if (filePath == null) {
            throw new DataPersistenceException("null", "Repository file path cannot be null.", null);
        }
        this.filePath = filePath;
        this.entityClass = entityClass != null ? entityClass : resolveEntityClass();
        this.cache = new LinkedHashMap<>();
        this.gson = JsonStorageConfig.getGson();
        this.listType = TypeToken.getParameterized(List.class, this.entityClass).getType();
        loadFromFile();
    }

    @Override
    public synchronized void save(T entity) {
        if (entity == null) {
            throw new ValidationException("entity", "Entity to save cannot be null.");
        }
        ID id = extractId(entity);
        validateId(id);

        boolean existed = cache.containsKey(id);
        T previous = cache.put(id, entity);
        try {
            saveAtomically();
        } catch (DataPersistenceException e) {
            if (existed) {
                cache.put(id, previous);
            } else {
                cache.remove(id);
            }
            throw e;
        }
    }

    @Override
    public synchronized Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public synchronized void deleteById(ID id) {
        if (id == null || !cache.containsKey(id)) {
            return;
        }

        T previous = cache.remove(id);
        try {
            saveAtomically();
        } catch (DataPersistenceException e) {
            cache.put(id, previous);
            throw e;
        }
    }

    @Override
    public synchronized boolean existsById(ID id) {
        return id != null && cache.containsKey(id);
    }

    protected abstract ID extractId(T entity);

    protected final synchronized void loadFromFile() {
        if (Files.notExists(filePath)) {
            cache.clear();
            return;
        }
        if (Files.isDirectory(filePath)) {
            throw new DataPersistenceException(filePath.toString(), "Expected a JSON file but found a directory: " + filePath, null);
        }
        if (!Files.isReadable(filePath)) {
            throw new DataPersistenceException(filePath.toString(), "JSON data file is not readable: " + filePath, null);
        }

        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            if (content.isBlank()) {
                cache.clear();
                return;
            }

            JsonElement root = JsonParser.parseString(content);
            if (!root.isJsonArray()) {
                throw new DataPersistenceException(filePath.toString(), "Corrupted JSON data: expected a root JSON array in " + filePath, null);
            }

            List<T> items = gson.fromJson(root, listType);
            Map<ID, T> loaded = new LinkedHashMap<>();
            for (T entity : items) {
                if (entity == null) {
                    throw new DataPersistenceException(filePath.toString(), "Corrupted JSON data: null record found in " + filePath, null);
                }
                ID id = extractId(entity);
                if (id == null || (id instanceof String s && s.isBlank())) {
                    throw new DataPersistenceException(filePath.toString(), "Corrupted JSON data: record with missing ID in " + filePath, null);
                }
                if (loaded.containsKey(id)) {
                    throw new DataPersistenceException(filePath.toString(), "Corrupted JSON data: duplicate ID '" + id + "' in " + filePath, null);
                }
                loaded.put(id, entity);
            }

            cache.clear();
            cache.putAll(loaded);
        } catch (DataPersistenceException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(filePath.toString(), "Failed to load JSON data from file: " + filePath, e);
        }
    }

    protected synchronized void saveAtomically() {
        Path absoluteTarget = filePath.toAbsolutePath();
        if (Files.isDirectory(absoluteTarget)) {
            throw new DataPersistenceException(filePath.toString(), "Cannot overwrite a directory as a JSON file: " + filePath, null);
        }

        Path parent = absoluteTarget.getParent();
        Path tempPath = null;

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tempDir = parent != null ? parent : Path.of(".").toAbsolutePath();
            tempPath = Files.createTempFile(tempDir, absoluteTarget.getFileName().toString() + ".", ".tmp");

            try (BufferedWriter writer = Files.newBufferedWriter(tempPath, StandardCharsets.UTF_8)) {
                gson.toJson(new ArrayList<>(cache.values()), listType, writer);
                writer.flush();
            }

            try {
                Files.move(tempPath, absoluteTarget, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempPath, absoluteTarget, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            deleteTempFileIfExists(tempPath);
            throw new DataPersistenceException(filePath.toString(), "Failed to persist JSON data atomically to file: " + filePath, e);
        }
    }

    protected void deleteTempFileIfExists(Path tempPath) {
        if (tempPath == null) {
            return;
        }
        try {
            Files.deleteIfExists(tempPath);
        } catch (IOException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private Class<T> resolveEntityClass() {
        Class<?> current = getClass();
        while (current != null && current != Object.class) {
            Type genericSuper = current.getGenericSuperclass();
            if (genericSuper instanceof ParameterizedType pt && pt.getRawType() == FileRepository.class) {
                Type entityType = pt.getActualTypeArguments()[0];
                if (entityType instanceof Class<?> clazz) {
                    return (Class<T>) clazz;
                }
                if (entityType instanceof ParameterizedType innerPt && innerPt.getRawType() instanceof Class<?> clazz) {
                    return (Class<T>) clazz;
                }
            }
            current = current.getSuperclass();
        }
        throw new ValidationException("entityClass", "Could not infer entity class for " + getClass().getName() + ".");
    }

    private void validateId(ID id) {
        if (id == null || (id instanceof String s && s.isBlank())) {
            throw new ValidationException("id", "Entity ID cannot be null or blank.");
        }
    }
}
