package com.clinic.clinic.ClinicManagementSystem.config;

import com.clinic.clinic.ClinicManagementSystem.models.User;
import com.clinic.clinic.ClinicManagementSystem.models.enums.AccountStatus;
import com.clinic.clinic.ClinicManagementSystem.models.enums.Role;
import com.clinic.clinic.ClinicManagementSystem.repositories.UserRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
public class AdminInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;
    @Value("${app.admin.password:}")
    private String adminPassword;
    @Value("${app.admin.phone:0500000000}")   // must match the phone regex
    private String adminPhone;

    public AdminInitializer(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            return;                                   // bootstrap disabled
        }
        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        if (userRepo.existsByEmail(email)) {
            return;                                   // already created on a previous start
        }

        User admin = new User();
        admin.setFullName("System Admin");
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setPhone(adminPhone);
        admin.setRole(Role.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        userRepo.save(admin);

        log.info("Initial admin created: {}", email);  // never log the password
    }
}
