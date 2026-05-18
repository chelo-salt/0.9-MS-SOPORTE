package cl.municipalidad.soporte.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class NotificacionesClient {

    private final WebClient webClientNotificaciones;

    public NotificacionesClient(WebClient webClientNotificaciones) {
        this.webClientNotificaciones = webClientNotificaciones;
    }

    /**
     * Envía una alerta al microservicio de notificaciones por red.
     * Cuenta con fallback seguro por si ms-notificaciones está apagado (.onErrorReturn).
     */
    public Mono<Void> emitirAlertaTicket(String correoDestinatario, String asunto, String mensaje) {
        DtoInternalNotificacionRequest request = new DtoInternalNotificacionRequest(correoDestinatario, asunto, mensaje);

        return webClientNotificaciones.post()
                .uri("/api/v1/notificaciones/enviar")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorResume(e -> {
                    System.out.println("⚠️ Falló el envío de alerta remota, activando contingencia pasiva.");
                    return Mono.empty();
                });
    }

    // 📦 DTO interno de transporte exclusivo para el canal de red
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private static class DtoInternalNotificacionRequest {
        private String destinatario;
        private String asunto;
        private String mensaje;
    }
}