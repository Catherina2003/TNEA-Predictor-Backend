package com.tnea.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS configuration.
 *
 * allowCredentials=true is required for httpOnly cookie to be sent cross-origin.
 * allowedOriginPatterns (not allowedOrigins) is required when allowCredentials=true
 * — Spring Security rejects wildcard "*" with credentials.
 *
 * Dev:  http://localhost:3000
 * Prod: https://*.vercel.app  +  your custom domain
 *
 * Add prod domains to ALLOWED_ORIGINS when deploying.
 */
@Configuration
public class CorsConfig {

    private static final List<String> ALLOWED_ORIGINS = List.of(
            "http://localhost:3000",
            "http://localhost:3001",
            "https://*.vercel.app"
            // Add production custom domain here when ready: "https://tnea-predictor.com"
    );

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(ALLOWED_ORIGINS);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);          // Required for cookies
        config.setMaxAge(3600L);                   // Preflight cache 1 hour

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}