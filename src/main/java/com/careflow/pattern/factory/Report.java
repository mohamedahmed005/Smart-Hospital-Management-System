package com.careflow.pattern.factory;

import java.time.LocalDateTime;
import java.util.List;

public interface Report {
    String getTitle();
    LocalDateTime getGeneratedAt();
    String generateContent();
    List<String[]> exportSummaryRows();
}
