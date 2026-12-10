package com.arthur.switchboard.config;

import com.arthur.switchboard.repository.AdminRepository;
import com.arthur.switchboard.service.AdminService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "admin.initializer.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class AdminInitializer implements CommandLineRunner {

    private final AdminService adminService;
    private final AdminRepository adminRepository;

    public AdminInitializer(AdminService adminService, AdminRepository adminRepository) {
        this.adminService = adminService;
        this.adminRepository = adminRepository;
    }

    @Override
    public void run(String... args) {

        if (adminRepository.count() > 0) {
            return;
        }

        String username = System.getenv("ADMIN_USERNAME");
        String password = System.getenv("ADMIN_PASSWORD");

        if (username == null || username.isBlank()) {
            throw new IllegalStateException("A variável ADMIN_USERNAME não foi configurada.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalStateException("A variável ADMIN_PASSWORD não foi configurada.");
        }

        adminService.createAdmin(username, password);
    }
}
