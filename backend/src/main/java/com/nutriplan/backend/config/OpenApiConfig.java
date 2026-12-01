package com.nutriplan.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI (http://localhost:8123/swagger-ui.html): a page that lists every endpoint and lets you try them.
 * springdoc finds the controllers by itself; this only adds the title and the "Authorize" button for the JWT.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI nutriPlanApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("NutriPlan API")
                        .version("1.0")
                        .description("Smart weekly meal planner. To call protected endpoints: "
                                + "log in with POST /api/auth/login, copy the token, "
                                + "press \"Authorize\" and paste it."))
                // Every endpoint uses the "bearer" login below (register / login simply ignore it)
                .addSecurityItem(new SecurityRequirement().addList("bearer"))
                .components(new Components().addSecuritySchemes("bearer", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
