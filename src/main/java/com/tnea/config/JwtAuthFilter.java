package com.tnea.config;

import com.tnea.util.CookieUtil;
import com.tnea.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Runs once per request. Reads the JWT from the httpOnly "tnea_token" cookie,
 * validates it, and populates the SecurityContext so downstream code can call
 * SecurityContextHolder.getContext().getAuthentication().
 *
 * Principal = user email (String)
 * Credentials = null (token already validated)
 * Authorities = [ROLE_USER] always — admin routes are checked separately
 */
@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CookieUtil cookieUtil;

    public JwtAuthFilter(JwtUtil jwtUtil, CookieUtil cookieUtil) {
        this.jwtUtil = jwtUtil;
        this.cookieUtil = cookieUtil;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        cookieUtil.readJwtCookie(request).ifPresent(token -> {
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                return; // already authenticated in this request
            }
            if (!jwtUtil.validateToken(token)) {
                log.warn("Invalid or expired JWT token on request: {} {}", request.getMethod(), request.getRequestURI());
                return;
            }

            String email = jwtUtil.extractEmail(token);
            Integer userId = jwtUtil.extractUserId(token);

            log.debug("JWT valid — authenticating userId={}, email={}, uri={}",
                    userId, email, request.getRequestURI());

            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_USER"))
                    );

            auth.setDetails(new UserAuthDetails(userId, email,
                    new WebAuthenticationDetailsSource().buildDetails(request)));

            SecurityContextHolder.getContext().setAuthentication(auth);
        });

        filterChain.doFilter(request, response);
    }

    /**
     * Wrapper so controllers can extract userId cleanly:
     *   UserAuthDetails details = (UserAuthDetails) auth.getDetails();
     *   Integer userId = details.getUserId();
     */
    public record UserAuthDetails(
            Integer userId,
            String email,
            org.springframework.security.web.authentication.WebAuthenticationDetails webDetails
    ) {}
}