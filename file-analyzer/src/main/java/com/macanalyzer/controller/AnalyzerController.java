package com.macanalyzer.controller;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.macanalyzer.model.AnalysisReport;
import com.macanalyzer.model.FavoriteReport;
import com.macanalyzer.model.User;
import com.macanalyzer.repository.FavoriteRepository;
import com.macanalyzer.repository.UserRepository;
import com.macanalyzer.service.AnalyzerService;
import com.macanalyzer.service.PdfService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/api/analyzer")
public class AnalyzerController {

    @Autowired
    private AnalyzerService analyzerService;
    @Autowired
    private PdfService pdfService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FavoriteRepository favoriteRepository;

    @PostMapping("/upload")
    public String handleUpload(@RequestParam("files") MultipartFile[] files, Model model, HttpSession session) {
        try {
            User user = (User) session.getAttribute("loggedInUser");
            if (user == null)
                return "redirect:/login";

            List<AnalysisReport> currentReports = analyzerService.analyzeMultipleFiles(files);

            if (currentReports != null && !currentReports.isEmpty()) {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                currentReports.forEach(r -> r.setAnalysisDate(timestamp));

                List<List<AnalysisReport>> allSessionReports = (List<List<AnalysisReport>>) session
                        .getAttribute("allSessionReports");
                if (allSessionReports == null)
                    allSessionReports = new ArrayList<>();
                allSessionReports.add(currentReports);

                session.setAttribute("allSessionReports", allSessionReports);
                session.setAttribute("reportList", currentReports);
                updateUserStatistics(user);
            }
            model.addAttribute("allResults", currentReports);
            return "analyzer";
        } catch (Exception e) {
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/view-report/{index}")
    public String viewSpecificReport(@PathVariable("index") int index, HttpSession session, Model model) {
        List<List<AnalysisReport>> allSessionReports = (List<List<AnalysisReport>>) session.getAttribute("allSessionReports");
        if (allSessionReports != null && index < allSessionReports.size()) {
            List<AnalysisReport> selected = allSessionReports.get(index);
            session.setAttribute("reportList", selected);
            model.addAttribute("allResults", selected);
            return "analyzer";
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/add-favorite/{index}")
    public String addToFavorite(@PathVariable("index") int index, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        List<AnalysisReport> currentReports = (List<AnalysisReport>) session.getAttribute("reportList");

        if (user != null && currentReports != null && index >= 0 && index < currentReports.size()) {
            AnalysisReport reportData = currentReports.get(index);

            // ✅ NEW LOGIC: Check if this file name already exists for this user
            boolean alreadyExists = favoriteRepository.existsByUsernameAndFileName(
                    user.getUsername(),
                    reportData.getFileName());

            if (!alreadyExists) {
                FavoriteReport fav = new FavoriteReport();
                fav.setUsername(user.getUsername());
                fav.setFileName(reportData.getFileName());
                fav.setScore(reportData.getComplexityScore());
                fav.setAnalysisDate(reportData.getAnalysisDate());
                favoriteRepository.save(fav);
            }
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/download-pdf")
    public ResponseEntity<InputStreamResource> downloadPdf(HttpSession session) {
        List<AnalysisReport> reports = (List<AnalysisReport>) session.getAttribute("reportList");
        ByteArrayInputStream bis = pdfService.generateReport(reports);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=Analysis_Report.pdf");
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }

    private void updateUserStatistics(User user) {
        user.setTotalFilesAnalyzed((user.getTotalFilesAnalyzed() != null ? user.getTotalFilesAnalyzed() : 0) + 1);
        user.setLastAnalyzeDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        userRepository.save(user);
    }
}