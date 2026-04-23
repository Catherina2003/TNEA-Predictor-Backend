package com.tnea.admin;

import com.tnea.admin.dto.AdminLoginRequest;
import com.tnea.admin.dto.AdminLoginResponse;
import com.tnea.admin.dto.AdminSetupRequest;
import com.tnea.entity.Admin;
import com.tnea.exception.BadRequestException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin authentication endpoints.
 *
 * PUBLIC (no padlock):
 *   POST /api/admin/setup   — one-time admin account creation
 *   POST /api/admin/login   — admin login, sets admin_session cookie
 *
 * PROTECTED (admin padlock):
 *   POST /api/admin/logout  — invalidates admin session
 *   GET  /api/admin/ping    — session health check
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin Auth", description = "Admin account setup, login, logout")
public class AdminAuthController {

    private final AdminRepository adminRepository;
    private final AdminSessionStore sessionStore;
    private final PasswordEncoder passwordEncoder;

    public AdminAuthController(AdminRepository adminRepository,
                               AdminSessionStore sessionStore,
                               PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.sessionStore = sessionStore;
        this.passwordEncoder = passwordEncoder;
    }

    // ── Setup — PUBLIC (no padlock) ────────────────────────────────────────

    /**
     * ONE-TIME endpoint. Disabled automatically once an admin exists.
     * Password must be at least 12 characters.
     * Example: {"email": "admin@tnea.com", "password": "Admin@123456"}
     */


    @PostMapping("/setup")
    public ResponseEntity<?> setup(@Valid @RequestBody AdminSetupRequest req) {
        if (adminRepository.count() > 0) {
            log.warn("Admin setup attempted but admin already exists");
            return ResponseEntity.status(409)
                    .body(Map.of("message", "Admin account already exists. Setup is disabled."));
        }

        Admin admin = Admin.builder()
                .email(req.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(req.password()))
                .build();

        adminRepository.save(admin);
        log.info("Admin account created — email={}", admin.getEmail());

        return ResponseEntity.ok(Map.of(
                "message", "Admin account created successfully. This endpoint is now disabled."
        ));
    }

    // ── Login — PUBLIC (no padlock) ────────────────────────────────────────

    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AdminLoginRequest req,
                                   HttpServletResponse response) {
        log.info("Admin login attempt — email={}", req.email());

        Admin admin = adminRepository.findByEmail(req.email().toLowerCase().trim())
                .orElseThrow(() -> {
                    log.warn("Admin login failed — email not found: {}", req.email());
                    return new BadRequestException("Invalid admin credentials");
                });

        if (!passwordEncoder.matches(req.password(), admin.getPasswordHash())) {
            log.warn("Admin login failed — wrong password for: {}", req.email());
            throw new BadRequestException("Invalid admin credentials");
        }

        String sessionId = sessionStore.createSession(admin.getId(), admin.getEmail());

        boolean isSecure = false; // set true in prod
        String cookieHeader = String.format(
                "%s=%s; Max-Age=%d; Path=/api/admin; HttpOnly; SameSite=Lax%s",
                AdminSessionStore.ADMIN_COOKIE, sessionId,
                8 * 3600,
                isSecure ? "; Secure" : ""
        );
        response.addHeader("Set-Cookie", cookieHeader);

        log.info("Admin login successful — email={}", admin.getEmail());
        return ResponseEntity.ok(new AdminLoginResponse(
                admin.getEmail(), "Admin login successful"));
    }

    // ── Logout — PROTECTED (admin_session cookie required) ─────────────────

    @SecurityRequirement(name = "AdminCookieAuth")
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request,
                                    HttpServletResponse response) {
        if (request.getCookies() != null) {
            for (var cookie : request.getCookies()) {
                if (AdminSessionStore.ADMIN_COOKIE.equals(cookie.getName())) {
                    sessionStore.invalidate(cookie.getValue());
                    break;
                }
            }
        }
        response.addHeader("Set-Cookie",
                AdminSessionStore.ADMIN_COOKIE + "=; Max-Age=0; Path=/api/admin; HttpOnly");
        log.info("Admin logged out");
        return ResponseEntity.ok(Map.of("message", "Admin logged out successfully"));
    }

    // ── Ping — PROTECTED (admin_session cookie required) ───────────────────

    @SecurityRequirement(name = "AdminCookieAuth")
    @GetMapping("/ping")
    public ResponseEntity<?> ping() {
        return ResponseEntity.ok(Map.of("message", "Admin session valid"));
    }
}