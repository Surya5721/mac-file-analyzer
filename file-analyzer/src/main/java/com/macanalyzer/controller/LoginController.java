package com.macanalyzer.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.macanalyzer.model.AnalysisReport;
import com.macanalyzer.model.FavoriteReport;
import com.macanalyzer.model.User;
import com.macanalyzer.repository.FavoriteRepository;
import com.macanalyzer.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    // --- 1. LANDING & LOGIN ---
    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session, Model model) {
        User user = userRepository.findByUsername(username);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        if (user != null && encoder.matches(password, user.getPassword())) {
            session.setAttribute("loggedInUser", user);
            session.setAttribute("username", user.getUsername());

            if ("ADMIN".equals(user.getRole())) {
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/dashboard";
            }
        }
        return "redirect:/login?error=true";
    }

    // --- 2. SIGNUP ---
    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String processSignup(@RequestParam String username,
                                @RequestParam String email,
                                @RequestParam String password) {
        try {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(encoder.encode(password));
            newUser.setRole("USER");
            newUser.setTotalFilesAnalyzed(0);
            newUser.setLastAnalyzeDate("Never");

            userRepository.save(newUser);
            return "redirect:/login?signupSuccess=true";
        } catch (Exception e) {
            return "redirect:/signup?error=exists";
        }
    }

    // --- 3. USER DASHBOARD ---
   @GetMapping("/dashboard")
public String userDashboard(HttpSession session, Model model) {
    User sessionUser = (User) session.getAttribute("loggedInUser");
    if (sessionUser == null) return "redirect:/login";

    // 1. Refresh user data from DB for stats
    User updatedUser = userRepository.findById(sessionUser.getId()).orElse(sessionUser);
    List<FavoriteReport> favorites = favoriteRepository.findByUsername(updatedUser.getUsername());

    // 2. ✅ CRITICAL FIX: Get the scan reports from the session
    List<List<AnalysisReport>> allReports = (List<List<AnalysisReport>>) session.getAttribute("allSessionReports");
    
    // If null, provide an empty list so Thymeleaf loop doesn't fail
    if (allReports == null) {
        allReports = new ArrayList<>();
    }

    // 3. Add everything to the model
    model.addAttribute("username", updatedUser.getUsername());
    model.addAttribute("totalFilesAnalyzed", updatedUser.getTotalFilesAnalyzed());
    model.addAttribute("lastAnalyzeDate", updatedUser.getLastAnalyzeDate());
    model.addAttribute("favoritesList", favorites);
    
    // ✅ Add this line so your HTML loops can see the data
    model.addAttribute("allSessionReports", allReports); 

    return "dashboard";
}

    // --- 4. ADMIN DASHBOARD (Fixes 404) ---
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        User admin = (User) session.getAttribute("loggedInUser");
        if (admin == null || !"ADMIN".equals(admin.getRole())) return "redirect:/login";

        List<User> allUsers = userRepository.findAll();
        model.addAttribute("users", allUsers);
        return "admin-dashboard";
    }

    // --- 5. VIEW USER HISTORY (Admin Only) ---
    @GetMapping("/admin/history/{id}")
    public String viewUserHistory(@PathVariable("id") Long id, HttpSession session, Model model) {
        User admin = (User) session.getAttribute("loggedInUser");
        if (admin == null || !"ADMIN".equals(admin.getRole())) return "redirect:/login";

        User targetUser = userRepository.findById(id).orElse(null);
        if (targetUser != null) {
            model.addAttribute("selectedUser", targetUser);
            // Fetch that specific user's favorites from DB
            List<FavoriteReport> userFavorites = favoriteRepository.findByUsername(targetUser.getUsername());
            model.addAttribute("userFavorites", userFavorites);
            return "user-history"; 
        }
        return "redirect:/admin/dashboard?error=notfound";
    }

    // --- 6. DELETE FAVORITE (Admin cleaning tool) ---
    @GetMapping("/admin/delete-favorite/{id}/{userId}")
    public String deleteFavorite(@PathVariable("id") Long id, @PathVariable("userId") Long userId, HttpSession session) {
        User admin = (User) session.getAttribute("loggedInUser");
        if (admin != null && "ADMIN".equals(admin.getRole())) {
            favoriteRepository.deleteById(id);
        }
        return "redirect:/admin/history/" + userId;
    }

    // --- 7. ADMIN ACTIONS (Delete User) ---
    @GetMapping("/admin/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id, HttpSession session) {
        User admin = (User) session.getAttribute("loggedInUser");
        if (admin == null || !"ADMIN".equals(admin.getRole())) return "redirect:/login";

        userRepository.deleteById(id);
        return "redirect:/admin/dashboard?success=deleted";
    }

    // --- 8. LOGOUT ---
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}