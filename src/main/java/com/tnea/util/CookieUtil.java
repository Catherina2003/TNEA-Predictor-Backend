package com.tnea.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

/**
 * Centralises all cookie creation and clearing logic.
 *
 * JWT cookie  : name="tnea_token", httpOnly, SameSite=Lax (dev) / None+Secure (prod)
 * Session cookie: name="reg_session", httpOnly, SameSite=Lax — used during registration wizard only
 *
 * SameSite strategy:
 *   - Dev (HTTP localhost): SameSite=Lax, Secure=false
 *   - Prod (Vercel → EC2 cross-origin HTTPS): SameSite=None, Secure=true
 *   We detect prod by checking if the request is over HTTPS.
 */
@Component
public class CookieUtil {

    public static final String JWT_COOKIE     = "tnea_token";
    public static final String SESSION_COOKIE = "reg_session";

    private static final int JWT_MAX_AGE     = 86400;      // 24 h in seconds
    private static final int SESSION_MAX_AGE = 3600;       // 1 h — wizard must complete within 1 hour

    // ── Set cookies ────────────────────────────────────────────────────────

    public void setJwtCookie(HttpServletResponse response, String token, boolean secure) {
        addCookie(response, JWT_COOKIE, token, JWT_MAX_AGE, secure);
    }

    public void setSessionCookie(HttpServletResponse response, String sessionId, boolean secure) {
        addCookie(response, SESSION_COOKIE, sessionId, SESSION_MAX_AGE, secure);
    }

    // ── Clear cookies ──────────────────────────────────────────────────────

    public void clearJwtCookie(HttpServletResponse response, boolean secure) {
        addCookie(response, JWT_COOKIE, "", 0, secure);
    }

    public void clearSessionCookie(HttpServletResponse response, boolean secure) {
        addCookie(response, SESSION_COOKIE, "", 0, secure);
    }

    // ── Read cookies ───────────────────────────────────────────────────────

    public Optional<String> readJwtCookie(HttpServletRequest request) {
        return readCookie(request, JWT_COOKIE);
    }

    public Optional<String> readSessionCookie(HttpServletRequest request) {
        return readCookie(request, SESSION_COOKIE);
    }

    // ── Detect secure context ──────────────────────────────────────────────

    /**
     * Returns true when the original request was made over HTTPS.
     * X-Forwarded-Proto is checked first (covers AWS ALB / reverse proxy).
     */
    public boolean isSecure(HttpServletRequest request) {
        String proto = request.getHeader("X-Forwarded-Proto");
        if (proto != null) return "https".equalsIgnoreCase(proto);
        return request.isSecure();
    }

    // ── Internal ───────────────────────────────────────────────────────────

    private void addCookie(HttpServletResponse response, String name,
                           String value, int maxAge, boolean secure) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        cookie.setSecure(secure);

        // SameSite header — Jakarta Cookie API doesn't expose SameSite directly,
        // so we append it via Set-Cookie header attribute.
        String sameSite = secure ? "None" : "Lax";
        String header = String.format(
                "%s=%s; Max-Age=%d; Path=/; HttpOnly; SameSite=%s%s",
                name, value, maxAge, sameSite, secure ? "; Secure" : ""
        );
        response.addHeader("Set-Cookie", header);
    }

    private Optional<String> readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return Optional.empty();
        return Arrays.stream(request.getCookies())
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }
}