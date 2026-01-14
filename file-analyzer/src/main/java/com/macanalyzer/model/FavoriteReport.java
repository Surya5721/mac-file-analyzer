package com.macanalyzer.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "favorites")
public class FavoriteReport implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String fileName;
    private int score;
    private String analysisDate;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(String analysisDate) { this.analysisDate = analysisDate; }
}