package com.techstore.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configura o Swagger UI (http://localhost:8080/swagger-ui.html).
 * O botão "Authorize" aceita o token JWT devolvido por POST /api/auth/login.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "TechStore API",
                version = "1.0",
                description = "API REST de e-commerce com catálogo, autenticação JWT, conta do usuário, "
                        + "pedidos e painel administrativo."),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Faça login em /api/auth/login e cole aqui o token (sem a palavra Bearer).")
public class OpenApiConfig {
}
