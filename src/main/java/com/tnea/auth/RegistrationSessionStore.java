package com.tnea.auth;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory store for registration wizard sessions.
 *
 * Key   : sessionId (UUID string) — sent to browser as httpOnly "reg_session" cookie
 * Value : RegistrationSession (accumulates steps 1–6)
 *
 * TTL: Sessions older than 1 hour are purged every 30 minutes by the scheduler.
 * This is intentionally simple for MVP single-instance deployment.
 * For multi-instance (AWS auto-scaling), replace with Redis.
 */
@Slf4j
@Component
public class RegistrationSessionStore {

    private static final int TTL_HOURS = 1;

    private final ConcurrentHashMap<String, RegistrationSession> store = new ConcurrentHashMap<>();

    // ── Create ─────────────────────────────────────────────────────────────

    /**
     * Creates a new session and returns its ID.
     * Called at the start of step 1.
     */
    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        store.put(sessionId, new RegistrationSession());
        log.debug("Registration session created [sessionId={}]", sessionId);
        return sessionId;
    }

    public Optional<RegistrationSession> get(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return Optional.empty();
        RegistrationSession session = store.get(sessionId);
        if (session == null) {
            log.debug("Session lookup — not found [sessionId={}]", sessionId);
            return Optional.empty();
        }
        if (isExpired(session)) {
            store.remove(sessionId);
            log.info("Session expired and removed on read [sessionId={}]", sessionId);
            return Optional.empty();
        }
        return Optional.of(session);
    }

    public void remove(String sessionId) {
        store.remove(sessionId);
        log.debug("Registration session removed [sessionId={}]", sessionId);
    }

    @Scheduled(fixedDelay = 30 * 60 * 1000)
    public void purgeExpiredSessions() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(TTL_HOURS);
        int before = store.size();
        store.entrySet().removeIf(e -> e.getValue().getCreatedAt().isBefore(cutoff));
        int removed = before - store.size();
        if (removed > 0) {
            log.info("Purged {} expired registration session(s). Active sessions: {}", removed, store.size());
        } else {
            log.debug("Session store TTL sweep — no expired sessions found. Active: {}", store.size());
        }
    }

    // ── Internal ───────────────────────────────────────────────────────────

    private boolean isExpired(RegistrationSession session) {
        return session.getCreatedAt().isBefore(LocalDateTime.now().minusHours(TTL_HOURS));
    }
}