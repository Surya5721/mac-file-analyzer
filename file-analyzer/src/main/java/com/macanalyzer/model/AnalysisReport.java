package com.macanalyzer.model;

import java.io.Serializable;

public class AnalysisReport implements Serializable {
    // 1. Basic Info
    private String fileName;
    private String fileType;
    private long size;
    
    // 2. Line Counts
    private int totalLines;
    private int blankLines;
    private int commentLines;
    
    // 3. Code Metrics
    private int variableCount;
    private int methodCount;
    
    // 4. Specific Loops & Conditions
    private int forLoops;
    private int whileLoops;
    private int switchConditions;
    private int ifConditions;
    
    // 5. Result Info
    private int complexityScore;
    private String suggestion;

    // ✅ THIS IS THE MISSING FIELD THAT SOLVES YOUR CONTROLLER ERROR
    private String analysisDate;

    // Default Constructor
    public AnalysisReport() {}

    // --- GETTERS AND SETTERS ---

    // ✅ This Specific Setter solves: currentReports.forEach(r -> r.setAnalysisDate(timestamp));
    public String getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(String analysisDate) { this.analysisDate = analysisDate; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }

    public int getTotalLines() { return totalLines; }
    public void setTotalLines(int totalLines) { this.totalLines = totalLines; }

    public int getBlankLines() { return blankLines; }
    public void setBlankLines(int blankLines) { this.blankLines = blankLines; }

    public int getCommentLines() { return commentLines; }
    public void setCommentLines(int commentLines) { this.commentLines = commentLines; }

    public int getVariableCount() { return variableCount; }
    public void setVariableCount(int variableCount) { this.variableCount = variableCount; }

    public int getMethodCount() { return methodCount; }
    public void setMethodCount(int methodCount) { this.methodCount = methodCount; }

    public int getForLoops() { return forLoops; }
    public void setForLoops(int forLoops) { this.forLoops = forLoops; }

    public int getWhileLoops() { return whileLoops; }
    public void setWhileLoops(int whileLoops) { this.whileLoops = whileLoops; }

    public int getSwitchConditions() { return switchConditions; }
    public void setSwitchConditions(int switchConditions) { this.switchConditions = switchConditions; }

    public int getIfConditions() { return ifConditions; }
    public void setIfConditions(int ifConditions) { this.ifConditions = ifConditions; }

    public int getComplexityScore() { return complexityScore; }
    public void setComplexityScore(int complexityScore) { this.complexityScore = complexityScore; }

    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}