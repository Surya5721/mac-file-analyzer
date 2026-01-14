package com.macanalyzer.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import org.springframework.stereotype.Service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.macanalyzer.model.AnalysisReport;

@Service
public class PdfService {

    public ByteArrayInputStream generateReport(List<AnalysisReport> reports) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Report Header
            document.add(new Paragraph("MAC Project Analyzer - Detailed Report")
                    .setFontSize(22)
                    .setBold());
            document.add(new Paragraph("Analysis Date: " + new java.util.Date() + "\n\n"));

            // Table with 7 columns for the metrics you requested
            float[] columnWidths = {4, 1, 1, 1, 1, 1, 1};
            Table table = new Table(UnitValue.createPointArray(columnWidths));
            table.setWidth(UnitValue.createPercentValue(100));

            // Adding Table Headers
            table.addHeaderCell("File Name");
            table.addHeaderCell("Lines");
            table.addHeaderCell("Vars");
            table.addHeaderCell("Methods");
            table.addHeaderCell("Loops");
            table.addHeaderCell("Ifs");
            table.addHeaderCell("Score");

            // Filling Table with Data from the List
            for (AnalysisReport report : reports) {
                table.addCell(report.getFileName());
                table.addCell(String.valueOf(report.getTotalLines()));
                table.addCell(String.valueOf(report.getVariableCount()));
                table.addCell(String.valueOf(report.getMethodCount()));
                table.addCell(String.valueOf(report.getForLoops() + report.getWhileLoops()));
                table.addCell(String.valueOf(report.getIfConditions()));
                table.addCell(report.getComplexityScore() + "%");
            }

            document.add(table);
            
            // Footer Suggestion
            document.add(new Paragraph("\nTotal Files Analyzed: " + reports.size()));
            document.add(new Paragraph("Status: Document generated successfully."));

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}