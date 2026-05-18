package cl.municipalidad.soporte.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClientNotificaciones() {
        return WebClient.builder()
                .baseUrl("http://localhost:8086") // 📬 Conexión directa con la central de alertas
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}