package com.medical.api.config;

        import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
        import io.swagger.v3.oas.annotations.security.SecurityScheme;
        import io.swagger.v3.oas.models.OpenAPI;
        import io.swagger.v3.oas.models.info.Info;
        import io.swagger.v3.oas.models.security.SecurityRequirement;
        import org.springframework.context.annotation.Bean;
        import org.springframework.context.annotation.Configuration;

// ensina o swagger como a api funciona, sem isso ele acha que é api pública
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
) // = minha api usa autenticação via Bearer Token (JWT)
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Medical Scheduling API")
                        .description("API para gerenciamento de consultas médicas")
                        .version("1.0.0"))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth")); // injeta forçadamente o token em todos os endpoints
    }
}