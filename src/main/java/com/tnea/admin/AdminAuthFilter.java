package com.tnea.admin;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Intercepts /api/admin/** requests.
 * Reads "admin_session" cookie, validates via AdminSessionStore,
 * and sets ROLE_ADMIN in SecurityContext if valid.
 *
 * Runs BEFORE JwtAuthFilter in the filter chain (registered in SecurityConfig).
 */
@Slf4j
@Component
public class AdminAuthFilter extends OncePerRequestFilter {

    private final AdminSessionStore sessionStore;

    public AdminAuthFilter(AdminSessionStore sessionStore) {
        this.sessionStore = sessionStore;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // Only applies to /api/admin/** — skip everything else
        if (!request.getRequestURI().startsWith("/api/admin/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Allow setup and login to pass through unauthenticated
        String uri = request.getRequestURI();
        if (uri.equals("/api/admin/login") || uri.equals("/api/admin/setup")) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<String> sessionId = readAdminCookie(request);

        if (sessionId.isEmpty() || !sessionStore.isValid(sessionId.get())) {
            log.warn("Unauthorized admin request — no valid admin_session cookie [URI={}]",
                    request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\":\"Admin authentication required\"}");
            return;
        }

        String email = sessionStore.getEmail(sessionId.get());
        Integer adminId = sessionStore.getAdminId(sessionId.get());

        log.debug("Admin request authenticated — adminId={}, email={}, URI={}",
                adminId, email, request.getRequestURI());

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                email, null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }

    private Optional<String> readAdminCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return Optional.empty();
        return Arrays.stream(request.getCookies())
                .filter(c -> AdminSessionStore.ADMIN_COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }
}