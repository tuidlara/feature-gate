package com.arthur.switchboard.controller;

import com.arthur.switchboard.dto.AdminLoginRequest;
import com.arthur.switchboard.entity.Admin;
import com.arthur.switchboard.service.AdminService;
import com.arthur.switchboard.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AdminController {

    private final AdminService adminService;
    private final JwtService jwtService;

    public AdminController(AdminService adminService, JwtService jwtService) {
        this.adminService = adminService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@Valid @RequestBody AdminLoginRequest request) {
        Admin admin = adminService.autenticar(request);

        String token = jwtService.gerarToken(admin);

        return ResponseEntity.ok(token);
    }
}