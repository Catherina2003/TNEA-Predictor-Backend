package com.tnea.auth;

import com.tnea.auth.dto.*;
import com.tnea.exception.BadRequestException;
import com.tnea.util.CookieUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Auth endpoints.
 *
 * PUBLIC (no padlock):
 *   POST /api/auth/register/step/1-6  — registration wizard
 *   GET  /api/auth/verify             — email verification
 *   POST /api/auth/login              — login
 *   POST /api/auth/forgot-password    — password reset request
 *   POST /api/auth/reset-password     — password reset confirm
 *
 * PROTECTED (JWT padlock):
 *   POST /api/auth/logout             — requires active JWT cookie
 *   GET  /api/auth/me                 — requires active JWT cookie
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Registration, login, email verification, password reset")
public class AuthController {

    private final AuthService authService;
    private final CookieUtil cookieUtil;

    public AuthController(AuthService authService, CookieUtil cookieUtil) {
        this.authService = authService;
        this.cookieUtil = cookieUtil;
    }

    // ── Registration wizard — PUBLIC ───────────────────────────────────────

    @SecurityRequirements
    @PostMapping("/register/step/1")
    public ResponseEntity<AuthDtos.MessageResponse> step1(
            @Valid @RequestBody RegisterStep1Request req,
            HttpServletRequest request,
            HttpServletResponse response) {
        log.info("POST /api/auth/register/step/1 — email={}", req.email());
        return ResponseEntity.ok(authService.registerStep1(req, request, response));
    }

    @SecurityRequirements
    @PostMapping("/register/step/2")
    public ResponseEntity<AuthDtos.MessageResponse> step2(
            @Valid @RequestBody RegisterStep2Request req,
            HttpServletRequest request) {
        String sessionId = getSessionIdOrThrow(request);
        log.info("POST /api/auth/register/step/2 — sessionId={}", sessionId);
        return ResponseEntity.ok(authService.registerStep2(sessionId, req));
    }

    @SecurityRequirements
    @PostMapping("/register/step/3")
    public ResponseEntity<AuthDtos.MessageResponse> step3(
            @Valid @RequestBody RegisterStep3Request req,
            HttpServletRequest request) {
        String sessionId = getSessionIdOrThrow(request);
        log.info("POST /api/auth/register/step/3 — sessionId={}", sessionId);
        return ResponseEntity.ok(authService.registerStep3(sessionId, req));
    }

    @SecurityRequirements
    @PostMapping("/register/step/4")
    public ResponseEntity<AuthDtos.MessageResponse> step4(
            @Valid @RequestBody RegisterStep4Request req,
            HttpServletRequest request) {
        String sessionId = getSessionIdOrThrow(request);
        log.info("POST /api/auth/register/step/4 — sessionId={}", sessionId);
        return ResponseEntity.ok(authService.registerStep4(sessionId, req));
    }

    @SecurityRequirements
    @PostMapping("/register/step/5")
    public ResponseEntity<AuthDtos.MessageResponse> step5(
            @RequestBody RegisterStep5Request req,
            HttpServletRequest request) {
        String sessionId = getSessionIdOrThrow(request);
        log.info("POST /api/auth/register/step/5 — sessionId={}", sessionId);
        return ResponseEntity.ok(authService.registerStep5(sessionId, req));
    }

    @SecurityRequirements
    @PostMapping("/register/step/6")
    public ResponseEntity<AuthDtos.MessageResponse> step6(
            @RequestBody RegisterStep6Request req,
            HttpServletRequest request,
            HttpServletResponse response) {
        String sessionId = getSessionIdOrThrow(request);
        log.info("POST /api/auth/register/step/6 (final) — sessionId={}", sessionId);
        return ResponseEntity.ok(authService.registerStep6(sessionId, req, response));
    }

    @SecurityRequirements
    @GetMapping("/verify")
    public ResponseEntity<AuthDtos.MessageResponse> verify(@RequestParam String token) {
        log.info("GET /api/auth/verify — token={}", token);
        return ResponseEntity.ok(authService.verifyEmail(token));
    }

    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(
            @Valid @RequestBody AuthDtos.LoginRequest req,
            HttpServletRequest request,
            HttpServletResponse response) {
        log.info("POST /api/auth/login — email={}", req.email());
        return ResponseEntity.ok(authService.login(req, request, response));
    }

    @SecurityRequirements
    @PostMapping("/forgot-password")
    public ResponseEntity<AuthDtos.MessageResponse> forgotPassword(
            @Valid @RequestBody AuthDtos.ForgotPasswordRequest req) {
        log.info("POST /api/auth/forgot-password — email={}", req.email());
        return ResponseEntity.ok(authService.forgotPassword(req));
    }

    @SecurityRequirements
    @PostMapping("/reset-password")
    public ResponseEntity<AuthDtos.MessageResponse> resetPassword(
            @Valid @RequestBody AuthDtos.ResetPasswordRequest req) {
        log.info("POST /api/auth/reset-password");
        return ResponseEntity.ok(authService.resetPassword(req));
    }

    // ── Protected — requires JWT cookie (padlock shown) ────────────────────

    @SecurityRequirement(name = "CookieAuth")
    @PostMapping("/logout")
    public ResponseEntity<AuthDtos.MessageResponse> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        log.info("POST /api/auth/logout");
        return ResponseEntity.ok(authService.logout(request, response));
    }

    @SecurityRequirement(name = "CookieAuth")
    @GetMapping("/me")
    public ResponseEntity<AuthDtos.AuthResponse> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            log.warn("GET /api/auth/me — unauthenticated request");
            return ResponseEntity.status(401).build();
        }
        String email = (String) authentication.getPrincipal();
        log.debug("GET /api/auth/me — email={}", email);
        return ResponseEntity.ok(authService.me(email));
    }

    // ── Internal ───────────────────────────────────────────────────────────

    private String getSessionIdOrThrow(HttpServletRequest request) {
        return cookieUtil.readSessionCookie(request)
                .orElseThrow(() -> {
                    log.warn("Request missing reg_session cookie — URI: {}", request.getRequestURI());
                    return new BadRequestException(
                            "Registration session not found. Please start from step 1.");
                });
    }
}