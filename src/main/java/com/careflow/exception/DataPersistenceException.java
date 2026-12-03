package com.careflow.exception;

public class DataPersistenceException extends HospitalException {
    private final String filePath;

    public DataPersistenceException(String filePath, String message, Throwable cause) {
        super("DATA_PERSISTENCE_ERROR", message, cause);
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}
