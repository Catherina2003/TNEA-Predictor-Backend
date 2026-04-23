package com.tnea.auth;

import com.tnea.auth.dto.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Held in-memory (ConcurrentHashMap) keyed by sessionId UUID.
 * Populated step-by-step as the wizard progresses.
 * Committed to DB atomically on step 6 completion.
 * Automatically expired after 1 hour (TTL enforced by RegistrationSessionStore).
 */
@Getter
@Setter
public class RegistrationSession {

    // ── Wizard state ───────────────────────────────────────────────────────

    private RegisterStep1Request step1;
    private RegisterStep2Request step2;
    private RegisterStep3Request step3;
    private RegisterStep4Request step4;
    private RegisterStep5Request step5;
    private RegisterStep6Request step6;

    /** Tracks the highest step completed — used by frontend to resume on refresh */
    private int completedStep = 0;

    // ── TTL ────────────────────────────────────────────────────────────────

    /** Set at session creation — store cleans up sessions older than 1 hour */
    private final LocalDateTime createdAt = LocalDateTime.now();

    // ── Convenience ────────────────────────────────────────────────────────

    public boolean isStepCompleted(int step) {
        return completedStep >= step;
    }

    public boolean isReadyToCommit() {
        // Steps 1–4 are mandatory; 5 and 6 are optional so wizard always sends them
        return step1 != null && step2 != null && step3 != null
                && step4 != null && step5 != null && step6 != null;
    }
}