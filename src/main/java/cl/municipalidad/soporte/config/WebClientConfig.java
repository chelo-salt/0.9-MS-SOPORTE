package cl.municipalidad.soporte.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${services.notificaciones.url}")
    private String notificacionesUrl;

    @Bean
    public WebClient webClientNotificaciones() {
        return WebClient.builder()
                .baseUrl(notificacionesUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}