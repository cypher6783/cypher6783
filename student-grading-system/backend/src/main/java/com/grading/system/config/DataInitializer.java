package com.grading.system.config;

import com.grading.system.model.User;
import com.grading.system.repository.UserRepository;
import com.grading.system.service.GradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private GradeService gradeService;

    @Override
    public void run(String... args) throws Exception {
        gradeService.initializeDefaultGradeScale();

        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("System Administrator");
            admin.setEmail("admin@grading.com");
            admin.setRole(User.Role.ADMIN);
            admin.setFirstLogin(false);
            admin.setActive(true);
            userRepository.save(admin);

            System.out.println("Default admin user created:");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
        }
    }
}
