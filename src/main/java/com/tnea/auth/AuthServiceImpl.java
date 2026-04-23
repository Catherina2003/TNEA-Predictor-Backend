package com.tnea.auth;

import com.tnea.auth.dto.*;
import com.tnea.cmnenum.PlanEnum;
import com.tnea.cmnenum.StreamEnum;
import com.tnea.college.DistrictRepository;
import com.tnea.college.VocationalGroupRepository;
import com.tnea.entity.District;
import com.tnea.entity.User;
import com.tnea.exception.BadRequestException;
import com.tnea.exception.ResourceNotFoundException;
import com.tnea.user.UserRepository;
import com.tnea.util.CookieUtil;
import com.tnea.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final VocationalGroupRepository vocationalGroupRepository;
    private final DistrictRepository districtRepository;
    private final RegistrationSessionStore sessionStore;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CookieUtil cookieUtil;
    private final JavaMailSender mailSender;

    public AuthServiceImpl(UserRepository userRepository,
                           VocationalGroupRepository vocationalGroupRepository,
                           DistrictRepository districtRepository,
                           RegistrationSessionStore sessionStore,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil,
                           CookieUtil cookieUtil,
                           JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.vocationalGroupRepository = vocationalGroupRepository;
        this.districtRepository = districtRepository;
        this.sessionStore = sessionStore;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.cookieUtil = cookieUtil;
        this.mailSender = mailSender;
    }

    // ── Registration wizard ────────────────────────────────────────────────

    @Override
    public AuthDtos.MessageResponse registerStep1(RegisterStep1Request req,
                                                  HttpServletRequest request,
                                                  HttpServletResponse response) {
        log.info("Registration step 1 initiated for email: {}", req.email());

        if (userRepository.existsByEmail(req.email().toLowerCase().trim())) {
            log.warn("Registration step 1 rejected — email already exists: {}", req.email());
            throw new BadRequestException("An account with this email already exists");
        }

        String sessionId = sessionStore.createSession();
        RegistrationSession session = sessionStore.get(sessionId)
                .orElseThrow(() -> new IllegalStateException("Failed to create registration session"));
        session.setStep1(req);
        session.setCompletedStep(1);

        boolean secure = cookieUtil.isSecure(request);
        cookieUtil.setSessionCookie(response, sessionId, secure);

        log.info("Registration step 1 complete — session created [sessionId={}]", sessionId);
        return new AuthDtos.MessageResponse("Step 1 complete");
    }

    @Override
    public AuthDtos.MessageResponse registerStep2(String sessionId, RegisterStep2Request req) {
        log.debug("Registration step 2 — sessionId={}, stream={}", sessionId, req.stream());
        RegistrationSession session = getSessionOrThrow(sessionId);

        if (req.stream() == StreamEnum.VOCATIONAL) {
            if (req.vocationalGroupName() == null || req.vocationalGroupName().isBlank()) {
                log.warn("Step 2 validation failed — vocational group name missing [sessionId={}]", sessionId);
                throw new BadRequestException("Vocational group name is required for vocational stream");
            }
            // Validate the name exists in DB
            vocationalGroupRepository.findByNameIgnoreCase(req.vocationalGroupName().trim())
                    .orElseThrow(() -> {
                        log.warn("Step 2 validation failed — unknown vocational group name='{}' [sessionId={}]",
                                req.vocationalGroupName(), sessionId);
                        return new BadRequestException(
                                "Vocational group '" + req.vocationalGroupName() + "' not found. " +
                                        "Please select from the available groups.");
                    });
        }

        session.setStep2(req);
        session.setCompletedStep(Math.max(session.getCompletedStep(), 2));
        log.info("Registration step 2 complete [sessionId={}]", sessionId);
        return new AuthDtos.MessageResponse("Step 2 complete");
    }

    @Override
    public AuthDtos.MessageResponse registerStep3(String sessionId, RegisterStep3Request req) {
        log.debug("Registration step 3 — sessionId={}", sessionId);
        RegistrationSession session = getSessionOrThrow(sessionId);

        if (Boolean.TRUE.equals(req.isDifferentlyAbled()) && req.daType() == null) {
            log.warn("Step 3 validation failed — DA type missing [sessionId={}]", sessionId);
            throw new BadRequestException("Disability type is required when differently abled is selected");
        }
        if (Boolean.TRUE.equals(req.isEminentSports()) &&
                (req.sportsAchievement() == null || req.sportsAchievement().isBlank())) {
            log.warn("Step 3 validation failed — sports achievement missing [sessionId={}]", sessionId);
            throw new BadRequestException("Sports achievement details are required");
        }

        session.setStep3(req);
        session.setCompletedStep(Math.max(session.getCompletedStep(), 3));
        log.info("Registration step 3 complete [sessionId={}]", sessionId);
        return new AuthDtos.MessageResponse("Step 3 complete");
    }

    @Override
    public AuthDtos.MessageResponse registerStep4(String sessionId, RegisterStep4Request req) {
        log.debug("Registration step 4 — sessionId={}, maths={}, s1={}, s2={}",
                sessionId, req.maths(), req.subject1(), req.subject2());
        RegistrationSession session = getSessionOrThrow(sessionId);
        session.setStep4(req);
        session.setCompletedStep(Math.max(session.getCompletedStep(), 4));
        log.info("Registration step 4 complete [sessionId={}]", sessionId);
        return new AuthDtos.MessageResponse("Step 4 complete");
    }

    @Override
    public AuthDtos.MessageResponse registerStep5(String sessionId, RegisterStep5Request req) {
        log.debug("Registration step 5 — sessionId={}, districtCount={}",
                sessionId, req.preferredDistrictNames() == null ? 0 : req.preferredDistrictNames().size());
        RegistrationSession session = getSessionOrThrow(sessionId);

        // Validate district names if provided
        if (req.preferredDistrictNames() != null && !req.preferredDistrictNames().isEmpty()) {
            List<String> trimmedNames = req.preferredDistrictNames().stream()
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();

            List<District> found = districtRepository.findByNameIgnoreCaseIn(trimmedNames);
            if (found.size() != trimmedNames.size()) {
                // Find which names didn't match
                List<String> foundNames = found.stream()
                        .map(d -> d.getName().toLowerCase())
                        .toList();
                List<String> unknown = trimmedNames.stream()
                        .filter(n -> !foundNames.contains(n.toLowerCase()))
                        .toList();
                log.warn("Step 5 — unknown district names: {} [sessionId={}]", unknown, sessionId);
                throw new BadRequestException("Unknown district(s): " + unknown +
                        ". Please select from the available districts.");
            }
        }

        session.setStep5(req);
        session.setCompletedStep(Math.max(session.getCompletedStep(), 5));
        log.info("Registration step 5 complete [sessionId={}]", sessionId);
        return new AuthDtos.MessageResponse("Step 5 complete");
    }

    @Override
    @Transactional
    public AuthDtos.MessageResponse registerStep6(String sessionId, RegisterStep6Request req,
                                                  HttpServletResponse response) {
        log.info("Registration step 6 (final commit) — sessionId={}", sessionId);
        RegistrationSession session = getSessionOrThrow(sessionId);

        session.setStep6(req);
        session.setCompletedStep(6);

        if (!session.isReadyToCommit()) {
            log.warn("Step 6 commit aborted — incomplete session [sessionId={}]", sessionId);
            throw new BadRequestException("Registration is incomplete. Please complete all steps.");
        }

        RegisterStep1Request s1 = session.getStep1();
        RegisterStep2Request s2 = session.getStep2();
        RegisterStep3Request s3 = session.getStep3();
        RegisterStep4Request s4 = session.getStep4();
        RegisterStep5Request s5 = session.getStep5();

        // Race condition guard
        if (userRepository.existsByEmail(s1.email().toLowerCase().trim())) {
            log.warn("Step 6 commit aborted — email race condition: {} [sessionId={}]",
                    s1.email(), sessionId);
            throw new BadRequestException("An account with this email already exists");
        }

        // Resolve district names → IDs → comma-separated string
        String districtIds = null;
        if (s5.preferredDistrictNames() != null && !s5.preferredDistrictNames().isEmpty()) {
            List<String> trimmedNames = s5.preferredDistrictNames().stream()
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
            if (!trimmedNames.isEmpty()) {
                List<District> districts = districtRepository.findByNameIgnoreCaseIn(trimmedNames);
                districtIds = districts.stream()
                        .map(d -> String.valueOf(d.getId()))
                        .collect(Collectors.joining(","));
            }
        }

        String verificationToken = UUID.randomUUID().toString();

        User user = User.builder()
                .name(s1.name().trim())
                .email(s1.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(s1.password()))
                .emailVerified(false)
                .verificationToken(verificationToken)
                .community(s2.community())
                .schoolBoard(s2.schoolBoard())
                .stream(s2.stream())
                .schoolType(s2.schoolType())
                .govtSchoolType(s2.govtSchoolType())
                .studiedClass6To12(s2.studiedClass6To12())
                .isFirstGenGraduate(s3.isFirstGenGraduate())
                .isDifferentlyAbled(s3.isDifferentlyAbled())
                .daType(s3.daType())
                .isExServicemenWard(s3.isExServicemenWard())
                .isEminentSports(s3.isEminentSports())
                .sportsAchievement(s3.sportsAchievement())
                .maths(s4.maths())
                .subject1(s4.subject1())
                .subject2(s4.subject2())
                .preferredDistrictIds(districtIds)
                // tneaRank is fully optional — null is valid
                .tneaRank(req != null ? req.tneaRank() : null)
                .plan(PlanEnum.FREE)
                .predictionCountToday(0)
                .build();

        // Resolve vocational group name → entity
        if (s2.stream() == StreamEnum.VOCATIONAL && s2.vocationalGroupName() != null) {
            vocationalGroupRepository.findByNameIgnoreCase(s2.vocationalGroupName().trim())
                    .ifPresent(user::setVocationalGroup);
        }

        userRepository.save(user);
        log.info("User registered successfully — email={}, id={}", user.getEmail(), user.getId());

        // Send verification email
        try {
            sendVerificationEmail(user.getEmail(), user.getName(), verificationToken);
            log.info("Verification email dispatched to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send verification email to {} — user still saved. Error: {}",
                    user.getEmail(), e.getMessage(), e);
            // Don't fail registration — user can request resend later
        }

        sessionStore.remove(sessionId);
        cookieUtil.clearSessionCookie(response, false);
        log.debug("Registration session cleared [sessionId={}]", sessionId);

        return new AuthDtos.MessageResponse(
                "Registration complete! Please check your email to verify your account.");
    }

    // ── Email verification ─────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthDtos.MessageResponse verifyEmail(String token) {
        log.info("Email verification attempt — token={}", token);
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> {
                    log.warn("Email verification failed — invalid token: {}", token);
                    return new BadRequestException("Invalid or expired verification link");
                });

        if (user.isEmailVerified()) {
            log.info("Email already verified for user: {}", user.getEmail());
            return new AuthDtos.MessageResponse("Email already verified. Please login.");
        }

        user.setEmailVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        log.info("Email verified successfully for user: {}", user.getEmail());
        return new AuthDtos.MessageResponse("Email verified successfully! You can now login.");
    }

    // ── Login / Logout ─────────────────────────────────────────────────────

    @Override
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req,
                                       HttpServletRequest request,
                                       HttpServletResponse response) {
        log.info("Login attempt — email: {}", req.email());
        User user = userRepository.findByEmail(req.email().toLowerCase().trim())
                .orElseThrow(() -> {
                    log.warn("Login failed — email not found: {}", req.email());
                    return new BadRequestException("Invalid email or password");
                });

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            log.warn("Login failed — incorrect password for email: {}", req.email());
            throw new BadRequestException("Invalid email or password");
        }

        if (!user.isEmailVerified()) {
            log.warn("Login blocked — email not verified for: {}", req.email());
            throw new BadRequestException(
                    "Please verify your email before logging in. Check your inbox for the verification link.");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getId());
        boolean secure = cookieUtil.isSecure(request);
        cookieUtil.setJwtCookie(response, token, secure);

        log.info("Login successful — userId={}, email={}", user.getId(), user.getEmail());
        return new AuthDtos.AuthResponse(
                user.getId(), user.getName(), user.getEmail(), user.isEmailVerified());
    }

    @Override
    public AuthDtos.MessageResponse logout(HttpServletRequest request,
                                           HttpServletResponse response) {
        boolean secure = cookieUtil.isSecure(request);
        cookieUtil.clearJwtCookie(response, secure);
        log.info("User logged out — JWT cookie cleared");
        return new AuthDtos.MessageResponse("Logged out successfully");
    }

    @Override
    public AuthDtos.AuthResponse me(String email) {
        log.debug("Fetching profile for authenticated user: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Authenticated user not found in DB — email: {}", email);
                    return new ResourceNotFoundException("User not found");
                });
        return new AuthDtos.AuthResponse(
                user.getId(), user.getName(), user.getEmail(), user.isEmailVerified());
    }

    // ── Password reset ─────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthDtos.MessageResponse forgotPassword(AuthDtos.ForgotPasswordRequest req) {
        log.info("Forgot password request — email: {}", req.email());
        userRepository.findByEmail(req.email().toLowerCase().trim()).ifPresentOrElse(
                user -> {
                    String resetToken = UUID.randomUUID().toString();
                    user.setPasswordResetToken(resetToken);
                    user.setPasswordResetExpiry(LocalDateTime.now().plusHours(1));
                    userRepository.save(user);
                    sendPasswordResetEmail(user.getEmail(), user.getName(), resetToken);
                    log.info("Password reset email sent to: {}", req.email());
                },
                () -> log.warn("Forgot password — no account found for email: {} (silent)", req.email())
        );
        return new AuthDtos.MessageResponse(
                "If an account with that email exists, a password reset link has been sent.");
    }

    @Override
    @Transactional
    public AuthDtos.MessageResponse resetPassword(AuthDtos.ResetPasswordRequest req) {
        log.info("Password reset attempt — token={}", req.token());
        User user = userRepository.findByPasswordResetToken(req.token())
                .orElseThrow(() -> {
                    log.warn("Password reset failed — invalid token: {}", req.token());
                    return new BadRequestException("Invalid or expired reset link");
                });

        if (user.getPasswordResetExpiry() == null ||
                user.getPasswordResetExpiry().isBefore(LocalDateTime.now())) {
            log.warn("Password reset failed — token expired for user: {}", user.getEmail());
            throw new BadRequestException("Reset link has expired. Please request a new one.");
        }

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        userRepository.save(user);

        log.info("Password reset successful for user: {}", user.getEmail());
        return new AuthDtos.MessageResponse("Password reset successfully. You can now login.");
    }

    // ── Internal helpers ───────────────────────────────────────────────────

    private RegistrationSession getSessionOrThrow(String sessionId) {
        return sessionStore.get(sessionId)
                .orElseThrow(() -> {
                    log.warn("Registration session not found or expired — sessionId={}", sessionId);
                    return new BadRequestException(
                            "Registration session expired or not found. Please start again.");
                });
    }

    private void sendVerificationEmail(String toEmail, String name, String token) {
        String link = "http://localhost:3000/verify-email?token=" + token;
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(toEmail);
        msg.setSubject("Verify your TNEA Predictor account");
        msg.setText(
                "Hi " + name + ",\n\n" +
                        "Thank you for registering with TNEA Counselling Predictor.\n\n" +
                        "Please verify your email address by clicking the link below:\n" +
                        link + "\n\n" +
                        "This link expires in 24 hours.\n\n" +
                        "If you did not create this account, please ignore this email.\n\n" +
                        "– TNEA Predictor Team"
        );
        mailSender.send(msg);
        log.info("Verification email sent to: {}", toEmail);
    }

    private void sendPasswordResetEmail(String toEmail, String name, String token) {
        String link = "http://localhost:3000/reset-password?token=" + token;
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(toEmail);
        msg.setSubject("Reset your TNEA Predictor password");
        msg.setText(
                "Hi " + name + ",\n\n" +
                        "We received a request to reset your TNEA Predictor password.\n\n" +
                        "Click the link below to reset your password:\n" +
                        link + "\n\n" +
                        "This link expires in 1 hour.\n\n" +
                        "If you did not request a password reset, please ignore this email.\n\n" +
                        "– TNEA Predictor Team"
        );
        mailSender.send(msg);
        log.info("Password reset email sent to: {}", toEmail);
    }
}