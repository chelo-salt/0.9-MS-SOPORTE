package cl.municipalidad.soporte.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
            .info(new Info()
                .title("Servicio de Gestión de Incidentes y Soporte (ms-soporte)")
                .version("1.0.0")
                .description("Microservicio encargado del levantamiento, asignación, seguimiento y resolución técnica de incidentes o reclamos de infraestructura en las canchas de la Municipalidad.")
                .contact(new Contact()
                    .name("Departamento de Soporte TI - Municipalidad")
                    .email("soporte.ti@municipalidad.cl")))
            .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
            .components(new Components()
                .addSecuritySchemes(securitySchemeName,
                    new SecurityScheme()
                        .name(securitySchemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Ingrese estrictamente el token JWT emitido por ms-auth (sin la palabra 'Bearer ').")));
    }
}