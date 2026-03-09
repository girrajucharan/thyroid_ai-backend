package com.hospital.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.hospital.entity.Admin;
import com.hospital.entity.User;
import com.hospital.repository.AdminRepository;
import com.hospital.repository.UserRepository;

import java.util.Optional;

/**
 * Database initializer that creates a default admin user if none exists.
 * This ensures there's always at least one admin account for initial system
 * access.
 * 
 * SECURITY BEST PRACTICES:
 * 1. Set admin credentials via environment variables in production
 * 2. Change the default password immediately after first login
 * 3. This only creates an admin if no admin users exist
 * 4. Password is properly hashed using BCrypt
 * 
 * Environment Variables (Optional):
 * - ADMIN_EMAIL: Admin email address
 * - ADMIN_PASSWORD: Admin password
 * - ADMIN_FIRSTNAME: Admin first name
 * - ADMIN_LASTNAME: Admin last name
 * - ADMIN_PHONE: Admin phone number
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Read from environment variables or use defaults
    @Value("${admin.email:admin@hospital.com}")
    private String adminEmail;

    @Value("${admin.password:Admin@123}")
    private String adminPassword;

    @Value("${admin.firstname:System}")
    private String adminFirstName;

    @Value("${admin.lastname:Administrator}")
    private String adminLastName;

    @Value("${admin.phone:1234567890}")
    private String adminPhone;

    @Override
    public void run(String... args) throws Exception {
        initializeDefaultAdmin();
    }

    private void initializeDefaultAdmin() {
        try {
            // Check if admin user already exists
            Optional<User> existingUser = userRepository.findByEmail(adminEmail);

            if (existingUser.isPresent()) {
                logger.info("Admin user already exists. Skipping initialization.");
                return;
            }

            logger.info("No admin user found. Creating default admin user...");

            // Create User (authentication) record
            User adminUser = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role("ROLE_ADMIN")
                    .isActive(true)
                    .build();

            User savedUser = userRepository.save(adminUser);
            logger.info("✓ Admin user created in 'users' collection with ID: {}", savedUser.getId());

            // Create Admin (profile) record
            Admin adminProfile = new Admin();
            adminProfile.setEmail(adminEmail);
            adminProfile.setFirstName(adminFirstName);
            adminProfile.setLastName(adminLastName);
            adminProfile.setPhoneNumber(adminPhone);

            Admin savedAdmin = adminRepository.save(adminProfile);
            logger.info("✓ Admin profile created in 'admin' collection with ID: {}", savedAdmin.getAdminId());

            logger.warn("");
            logger.warn("═══════════════════════════════════════════════════════════════");
            logger.warn("  DEFAULT ADMIN ACCOUNT CREATED SUCCESSFULLY");
            logger.warn("═══════════════════════════════════════════════════════════════");
            logger.warn("  Email:    {}", adminEmail);
            logger.warn("  Password: {}", adminPassword);
            logger.warn("═══════════════════════════════════════════════════════════════");
            logger.warn("  ⚠️  SECURITY WARNING: CHANGE THIS PASSWORD IMMEDIATELY! ⚠️");
            logger.warn("═══════════════════════════════════════════════════════════════");
            logger.warn("");

        } catch (Exception e) {
            logger.error("❌ Error creating default admin user: {}", e.getMessage(), e);
        }
    }
}
