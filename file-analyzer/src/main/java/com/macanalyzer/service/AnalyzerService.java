package com.macanalyzer.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.macanalyzer.model.AnalysisReport;

@Service
public class AnalyzerService {

    public List<AnalysisReport> analyzeMultipleFiles(MultipartFile[] files) throws IOException {
        List<AnalysisReport> reports = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            String fileName = file.getOriginalFilename();
            
            // ✅ Handles ZIP Files
            if (fileName != null && fileName.toLowerCase().endsWith(".zip")) {
                processZip(file.getInputStream(), reports);
            } 
            // ✅ Handles Individual Files or Folder Files (Browser sends folders as an array of files)
            else {
                AnalysisReport report = new AnalysisReport();
                report.setFileName(fileName);
                report.setSize(file.getSize()); 
                report.setFileType(getFileExtension(fileName));
                
                String content = new String(file.getBytes(), StandardCharsets.UTF_8);
                processContent(content, report);
                
                calculateQuality(report);
                reports.add(report);
            }
        }
        return reports;
    }

    private void processContent(String content, AnalysisReport report) {
        if (content == null || content.isEmpty()) return;
        String[] lines = content.split("\\r?\\n");
        report.setTotalLines(lines.length);

        for (String line : lines) {
            String trimmed = line.trim();
            
            // 1. Empty Lines
            if (trimmed.isEmpty()) {
                report.setBlankLines(report.getBlankLines() + 1);
                continue;
            }
            
            // 2. Comment Lines
            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*") || trimmed.startsWith("#")) {
                report.setCommentLines(report.getCommentLines() + 1);
                continue;
            }
            
            // 3. Loops (For, While, Do-While)
            if (trimmed.matches(".*\\bfor\\b.*")) report.setForLoops(report.getForLoops() + 1);
            if (trimmed.matches(".*\\bwhile\\b.*")) report.setWhileLoops(report.getWhileLoops() + 1);
            
            // 4. Conditions (If, Switch)
            if (trimmed.matches(".*\\bif\\b.*")) report.setIfConditions(report.getIfConditions() + 1);
            if (trimmed.matches(".*\\bswitch\\b.*")) report.setSwitchConditions(report.getSwitchConditions() + 1);
            
            // 5. Methods
            if (trimmed.contains("(") && (trimmed.contains("public") || trimmed.contains("private") || 
                trimmed.contains("void") || trimmed.contains("def") || trimmed.contains("func"))) {
                report.setMethodCount(report.getMethodCount() + 1);
            }
            
            // 6. Variables (Basic Detection)
            if (trimmed.matches(".*\\b(int|String|double|var|let|const|bool|boolean|float)\\b\\s+\\w+.*")) {
                report.setVariableCount(report.getVariableCount() + 1);
            }
        }
    }

    private void processZip(InputStream is, List<AnalysisReport> reports) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(is)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        baos.write(buffer, 0, len);
                    }
                    
                    byte[] contentBytes = baos.toByteArray();
                    AnalysisReport report = new AnalysisReport();
                    report.setFileName(entry.getName());
                    report.setSize((long) contentBytes.length); // ✅ More accurate size than entry.getSize()
                    report.setFileType(getFileExtension(entry.getName()));
                    
                    processContent(new String(contentBytes, StandardCharsets.UTF_8), report);
                    calculateQuality(report);
                    reports.add(report);
                }
                zis.closeEntry();
            }
        }
    }

    private String getFileExtension(String name) {
        if (name == null) return "Unknown";
        int lastIndex = name.lastIndexOf(".");
        return (lastIndex == -1) ? "Plain Text" : name.substring(lastIndex + 1).toUpperCase();
    }

    private void calculateQuality(AnalysisReport report) {
        // Logic: More nested structures reduce the health score
        int penalty = (report.getForLoops() * 5) + (report.getWhileLoops() * 5) + (report.getIfConditions() * 2);
        int score = Math.max(0, 100 - penalty);
        
        report.setComplexityScore(score);
        
        if (score > 85) report.setSuggestion("Excellent! Code is clean and modular.");
        else if (score > 60) report.setSuggestion("Good, but consider reducing nested loops/conditions.");
        else report.setSuggestion("Refactor recommended: High logical complexity detected.");
    }
}