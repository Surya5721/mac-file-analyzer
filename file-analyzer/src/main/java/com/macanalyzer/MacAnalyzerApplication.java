package com.macanalyzer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.macanalyzer.model.User;
import com.macanalyzer.repository.UserRepository;

// English: Excluding SecurityAutoConfiguration to allow our custom LoginController to work.
// Tamil: ஸ்பிரிங் செக்யூரிட்டியின் டிஃபால்ட் லாகின் பக்கத்தைத் தவிர்க்க இந்த 'exclude' அவசியம்.
@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class MacAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MacAnalyzerApplication.class, args);
    }

    /**
     * English: This method runs automatically when the server starts. It
     * ensures there is always at least one ADMIN account available.
     */
    @Bean
    CommandLineRunner initDatabase(UserRepository repository) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            
            if (repository.findByUsername("admin") == null) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123")); 
                admin.setRole("ADMIN");
                
                // English: Set default values to match the new admin-dashboard.html
                // Tamil: டேஷ்போர்டில் எர்ரர் வராமல் இருக்க ஆரம்ப மதிப்புகளை (Default values) கொடுக்கிறோம்.
                admin.setTotalFilesAnalyzed(0);
                admin.setLastAnalyzeDate("System Created");
                
                repository.save(admin);
                
                System.out.println("--------------------------------------");
                System.out.println("STATUS: Default Admin Created!");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
                System.out.println("--------------------------------------");
            } else {
                System.out.println("STATUS: Admin account already exists. Skipping creation.");
            }
        };
    }
}