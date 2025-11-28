package com.excelr.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.excelr.entity.User;
import com.excelr.repository.UserRepository;
import com.excelr.security.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtils jwt;

    public AuthController(UserRepository repo, PasswordEncoder encoder, JwtUtils jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        User user = new User();
        user.setUsername(body.get("username"));
        user.setEmail(body.get("email"));
        user.setPassword(encoder.encode(body.get("password")));
        user.setRoles(Set.of("ROLE_USER"));

        repo.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        User user = repo.findByUsername(body.get("username"))
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(body.get("password"), user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid password");
        }

        String token = jwt.generateToken(user.getUsername(), user.getRoles());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "roles", user.getRoles()
        ));
    }

    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdmin(@RequestBody Map<String, String> body) {
        User admin = new User();
        admin.setUsername(body.get("username"));
        admin.setEmail(body.get("email"));
        admin.setPassword(encoder.encode(body.get("password")));
        admin.setRoles(Set.of("ROLE_ADMIN", "ROLE_USER"));

        repo.save(admin);

        return ResponseEntity.ok("Admin created successfully");
    }
}
