package com.tnea.auth;

import com.tnea.auth.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    // ── Registration wizard ────────────────────────────────────────────────

    /** Step 1: validates + stores basic info, creates session, sets reg_session cookie */
    AuthDtos.MessageResponse registerStep1(RegisterStep1Request req,
                                           HttpServletRequest request,
                                           HttpServletResponse response);

    AuthDtos.MessageResponse registerStep2(String sessionId, RegisterStep2Request req);

    AuthDtos.MessageResponse registerStep3(String sessionId, RegisterStep3Request req);

    AuthDtos.MessageResponse registerStep4(String sessionId, RegisterStep4Request req);

    AuthDtos.MessageResponse registerStep5(String sessionId, RegisterStep5Request req);

    /** Step 6: final step — commits user to DB, sends verification email, clears session */
    AuthDtos.MessageResponse registerStep6(String sessionId, RegisterStep6Request req,
                                           HttpServletResponse response);

    // ── Email verification ─────────────────────────────────────────────────

    AuthDtos.MessageResponse verifyEmail(String token);

    // ── Login / Logout ─────────────────────────────────────────────────────

    AuthDtos.AuthResponse login(AuthDtos.LoginRequest req,
                                HttpServletRequest request,
                                HttpServletResponse response);

    AuthDtos.MessageResponse logout(HttpServletRequest request,
                                    HttpServletResponse response);

    /** Returns current user info from JWT — used by frontend on app load */
    AuthDtos.AuthResponse me(String email);

    // ── Password reset ─────────────────────────────────────────────────────

    AuthDtos.MessageResponse forgotPassword(AuthDtos.ForgotPasswordRequest req);

    AuthDtos.MessageResponse resetPassword(AuthDtos.ResetPasswordRequest req);
}