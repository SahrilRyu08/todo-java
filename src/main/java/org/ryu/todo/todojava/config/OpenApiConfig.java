package org.ryu.todo.todojava.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI todoOpenApi() {
        final String schemaName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Todo API - Java/Srping Boot")
                        .version("1.0.0")
                        .description("todo list backend with Jwt auth, CRUD, Pagination & Search"))
                .addSecurityItem(new SecurityRequirement().addList(schemaName))
                .components(new Components()
                        .addSecuritySchemes(schemaName, new SecurityScheme()
                                .name(schemaName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
