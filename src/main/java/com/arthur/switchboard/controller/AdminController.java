package com.arthur.switchboard.controller;

import com.arthur.switchboard.dto.AdminLoginRequest;
import com.arthur.switchboard.entity.Admin;
import com.arthur.switchboard.service.AdminService;
import com.arthur.switchboard.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Administrator authentication")
public class AdminController {

    private final AdminService adminService;
    private final JwtService jwtService;

    public AdminController(AdminService adminService, JwtService jwtService) {
        this.adminService = adminService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Administrator login",
            description = "Authenticates an administrator and returns a JWT token to access protected endpoints."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @ApiResponse(responseCode = "429", description = "Too many login attempts")
    })
    public ResponseEntity<String> login(@Valid @RequestBody AdminLoginRequest request) {
        Admin admin = adminService.autenticar(request);

        String token = jwtService.gerarToken(admin);

        return ResponseEntity.ok(token);
    }
}
