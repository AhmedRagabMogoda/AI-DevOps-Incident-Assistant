package com.ahmed.devopsassistant.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger metadata configuration.
 *
 * Phase 2 update: registers the "bearer-auth" security scheme now that JWT
 * authentication exists, so Swagger UI shows the padlock/"Authorize" button
 * and sends the token on protected endpoints.
 */
@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "bearer-auth";

    @Bean
    public OpenAPI devOpsAssistantOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI DevOps Incident Assistant API")
                        .description("AI-powered incident detection, root cause analysis, "
                                + "and DevOps monitoring platform.")
                        .version("v1.0.0 (Phase 7 - tests, CI/CD, final polish)"))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
