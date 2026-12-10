package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.AdminLoginRequest;
import com.arthur.switchboard.entity.Admin;
import com.arthur.switchboard.exception.AdminAlreadyExistsException;
import com.arthur.switchboard.repository.AdminRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Admin createAdmin(String username, String password) {

        if (adminRepository.findByUsername(username).isPresent()) {
            throw new AdminAlreadyExistsException("Username já cadastrado.");
        }

        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));

        return adminRepository.save(admin);
    }

    public Admin autenticar(AdminLoginRequest request) {
        Admin admin = adminRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Usuário ou senha inválidos."));

        if (!passwordEncoder.matches(request.password(), admin.getPassword())) {
            throw new BadCredentialsException("Usuário ou senha inválidos.");
        }

        return admin;
    }
}