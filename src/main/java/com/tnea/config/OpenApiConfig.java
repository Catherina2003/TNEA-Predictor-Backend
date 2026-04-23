package com.tnea.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures SpringDoc OpenAPI (Swagger UI).
 *
 * Security scheme is defined here but NOT applied globally.
 * Individual controllers use @SecurityRequirement("CookieAuth") or
 * @SecurityRequirement("AdminCookieAuth") to show padlocks only on
 * actually protected endpoints.
 *
 * 🔓 No padlock  = public endpoint
 * 🔒 CookieAuth  = requires JWT cookie (user endpoints)
 * 🔐 AdminCookieAuth = requires admin_session cookie (admin endpoints)
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TNEA Counselling Predictor API")
                        .description("""
                                Backend API for TNEA Counselling Predictor.
                                
                                **Authentication:** JWT stored in httpOnly cookie `tnea_token`.
                                Use Postman for full cookie-based testing — browsers block httpOnly cookie access.
                                
                                🔓 **No padlock** = public endpoint, no auth needed.
                                🔒 **Padlock** = requires valid JWT cookie (login first via /api/auth/login).
                                🔐 **Admin padlock** = requires admin_session cookie (/api/admin/login).
                                """)
                        .version("1.0.0"))
                // Schemes defined here — applied per-endpoint via @SecurityRequirement, NOT globally
                .components(new Components()
                        .addSecuritySchemes("CookieAuth", new SecurityScheme()
                                .name("tnea_token")
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .description("JWT token set after /api/auth/login. Use Postman for testing."))
                        .addSecuritySchemes("AdminCookieAuth", new SecurityScheme()
                                .name("admin_session")
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .description("Admin session cookie set after /api/admin/login.")));
    }
}