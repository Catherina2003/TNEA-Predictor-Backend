package com.tnea.config;

import com.tnea.admin.AdminAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Stateless Spring Security setup.
 *
 * Filter order (first → last):
 *   AdminAuthFilter        — handles /api/admin/** (sets ROLE_ADMIN or rejects with 401)
 *   JwtAuthFilter          — handles all other authenticated routes (sets ROLE_USER)
 *   UsernamePasswordAuth…  — Spring default (never actually triggered — we're stateless)
 *
 * Public endpoints (no JWT required):
 *   POST  /api/auth/**              — register, login, verify, forgot/reset password
 *   POST  /api/admin/login          — admin login (exempt from AdminAuthFilter)
 *   POST  /api/admin/setup          — one-time admin creation
 *   POST  /api/predict              — rate-limited but public
 *   GET   /api/colleges/**          — college browsing
 *   GET   /api/guide/**             — TNEA guide
 *   GET   /api/vocational-groups/** — wizard dropdown
 *   GET   /api/districts/**         — wizard dropdown
 *   GET   /api/export/results/pdf   — results PDF (rate-limited)
 *   /actuator/health               — health check
 *   /swagger-ui/**                 — API docs
 *   /v3/api-docs/**                — OpenAPI spec
 *
 * Admin endpoints:  /api/admin/** — require ROLE_ADMIN (AdminAuthFilter)
 * User endpoints:   everything else — require ROLE_USER (JwtAuthFilter)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final AdminAuthFilter adminAuthFilter;
    private final CorsConfig corsConfig;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter,
                          AdminAuthFilter adminAuthFilter,
                          CorsConfig corsConfig) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.adminAuthFilter = adminAuthFilter;
        this.corsConfig = corsConfig;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfig.corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Swagger / OpenAPI — public
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // Auth endpoints — fully public
                        .requestMatchers("/api/auth/**").permitAll()
                        // Admin setup + login — public (AdminAuthFilter handles the rest)
                        .requestMatchers("/api/admin/setup", "/api/admin/login").permitAll()
                        // Admin routes — require ROLE_ADMIN (set by AdminAuthFilter)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // Prediction — public but rate-limited in service layer
                        .requestMatchers("/api/predict").permitAll()
                        // Reference data — public
                        .requestMatchers("/api/vocational-groups/**").permitAll()
                        .requestMatchers("/api/districts/**").permitAll()
                        // College browsing — public
                        .requestMatchers("/api/colleges/**").permitAll()
                        // Guide — public
                        .requestMatchers("/api/guide/**").permitAll()
                        // Results PDF — public (rate-limited)
                        .requestMatchers("/api/export/results/pdf").permitAll()
                        // Actuator health — public
                        .requestMatchers("/actuator/health").permitAll()
                        // Everything else needs authentication
                        .anyRequest().authenticated()
                )
                // AdminAuthFilter runs first — handles /api/admin/** before JWT filter
                .addFilterBefore(adminAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthFilter, AdminAuthFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}