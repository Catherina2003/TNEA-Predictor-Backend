package com.tnea.admin;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side session store for the single admin account.
 *
 * Why not JWT for admin?
 * - There is exactly one admin — no scaling concern
 * - Server-side sessions can be invalidated instantly (JWT can't without a blocklist)
 * - Admin sessions are short-lived (8 hours) and activity-refreshed
 *
 * Cookie name: "admin_session"
 * TTL: 8 hours, refreshed on every authenticated admin request
 */
@Slf4j
@Component
public class AdminSessionStore {

    private static final int TTL_HOURS = 8;
    public static final String ADMIN_COOKIE = "admin_session";

    private record AdminSession(Integer adminId, String email, LocalDateTime lastActive) {}

    private final ConcurrentHashMap<String, AdminSession> store = new ConcurrentHashMap<>();

    // ── Create ─────────────────────────────────────────────────────────────

    public String createSession(Integer adminId, String email) {
        String sessionId = UUID.randomUUID().toString();
        store.put(sessionId, new AdminSession(adminId, email, LocalDateTime.now()));
        log.info("Admin session created — adminId={}, email={}", adminId, email);
        return sessionId;
    }

    // ── Validate ───────────────────────────────────────────────────────────

    /**
     * Validates session and refreshes TTL on success (sliding expiry).
     * Returns true if session is valid and not expired.
     */
    public boolean isValid(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return false;
        AdminSession session = store.get(sessionId);
        if (session == null) return false;

        if (session.lastActive().isBefore(LocalDateTime.now().minusHours(TTL_HOURS))) {
            store.remove(sessionId);
            log.info("Admin session expired and removed — sessionId={}", sessionId);
            return false;
        }

        // Refresh TTL (sliding window)
        store.put(sessionId, new AdminSession(session.adminId(), session.email(), LocalDateTime.now()));
        return true;
    }

    public String getEmail(String sessionId) {
        AdminSession session = store.get(sessionId);
        return session != null ? session.email() : null;
    }

    public Integer getAdminId(String sessionId) {
        AdminSession session = store.get(sessionId);
        return session != null ? session.adminId() : null;
    }

    // ── Invalidate ─────────────────────────────────────────────────────────

    public void invalidate(String sessionId) {
        store.remove(sessionId);
        log.info("Admin session invalidated — sessionId={}", sessionId);
    }

    // ── TTL cleanup ────────────────────────────────────────────────────────

    @Scheduled(fixedDelay = 60 * 60 * 1000) // every hour
    public void purgeExpiredSessions() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(TTL_HOURS);
        int before = store.size();
        store.entrySet().removeIf(e -> e.getValue().lastActive().isBefore(cutoff));
        int removed = before - store.size();
        if (removed > 0) {
            log.info("Purged {} expired admin session(s)", removed);
        }
    }
}