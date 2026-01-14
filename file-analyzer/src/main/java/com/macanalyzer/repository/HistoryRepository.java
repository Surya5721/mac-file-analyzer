package com.macanalyzer.repository;

import com.macanalyzer.model.AnalysisHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistoryRepository extends JpaRepository<AnalysisHistory, Long> {
    // English: Find all history records for a specific user ID
    // Tamil: ஒரு குறிப்பிட்ட பயனரின் ஹிஸ்டரியை மட்டும் எடுக்க உதவும்
    List<AnalysisHistory> findByUserId(Long userId);
}