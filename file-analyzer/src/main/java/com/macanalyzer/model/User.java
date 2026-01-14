package com.macanalyzer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password;
    private String email;
    private String role;

    // ✅ NEW FIELDS: Added to match admin-dashboard.html
    // Tamil: அட்மின் டேஷ்போர்டில் காட்ட வேண்டிய புதிய தகவல்கள்
    private Integer totalFilesAnalyzed = 0;
    private String lastAnalyzeDate = "Never";

    // --- CONSTRUCTORS ---
    public User() {}

    // --- GETTERS AND SETTERS ---
    // Tamil: இந்த கெட்டர் மற்றும் செட்டர் முறைகள் (Getters/Setters) மிகவும் அவசியம்.

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getTotalFilesAnalyzed() { return totalFilesAnalyzed; }
    public void setTotalFilesAnalyzed(Integer totalFilesAnalyzed) { 
        this.totalFilesAnalyzed = totalFilesAnalyzed; 
    }

    public String getLastAnalyzeDate() { return lastAnalyzeDate; }
    public void setLastAnalyzeDate(String lastAnalyzeDate) { 
        this.lastAnalyzeDate = lastAnalyzeDate; 
    }
}