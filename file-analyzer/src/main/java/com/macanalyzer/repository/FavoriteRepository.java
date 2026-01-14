package com.macanalyzer.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.macanalyzer.model.FavoriteReport;

@Repository
public interface FavoriteRepository extends JpaRepository<FavoriteReport, Long> {
    List<FavoriteReport> findByUsername(String username);

    // ✅ Only check if this file was EVER favorited by this user
    boolean existsByUsernameAndFileName(String username, String fileName);
}