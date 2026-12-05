package br.com.respawnmarine.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Documentação da API (Swagger UI): http://localhost:8080/swagger-ui.html */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Respawn Marine API", version = "0.2.0",
                description = "Voluntariado ambiental: ações de limpeza de praias, participação, validação por foto, "
                        + "gamificação, timeline, curtidas e comentários."),
        security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
public class OpenApiConfig {
}
