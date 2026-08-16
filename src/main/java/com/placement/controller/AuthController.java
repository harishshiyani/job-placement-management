package com.placement.controller;

import com.placement.dto.ApiResponse;
import com.placement.dto.LoginRequest;
import com.placement.model.Admin;
import com.placement.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AdminRepository adminRepository;

    @Autowired
    public AuthController(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginRequest request) {
        Optional<Admin> optionalAdmin = adminRepository.findByUsername(request.getUsername());

        if (optionalAdmin.isPresent()) {
            Admin admin = optionalAdmin.get();
            // Simple plain-text password match for development convenience
            if (admin.getPassword().equals(request.getPassword())) {
                Map<String, Object> data = new HashMap<>();
                data.put("username", admin.getUsername());
                data.put("fullName", admin.getFullName());
                data.put("email", admin.getEmail());
                data.put("token", "admin-session-token"); // standard static token for simplicity

                return ResponseEntity.ok(ApiResponse.success("Login successful", data));
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Invalid username or password"));
    }
}
