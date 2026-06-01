package cl.municipalidad.soporte.service;

import cl.municipalidad.soporte.client.NotificacionesClient;
import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.model.TicketModel;
import cl.municipalidad.soporte.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final NotificacionesClient notificacionesClient;

    /**
     *  Abre un nuevo ticket de soporte y simula alerta remota
     */
   @Transactional
    public DtoTicketResponse abrirTicket(DtoCrearTicketRequest request) {
        TicketModel ticket = new TicketModel();
        ticket.setIdUsuario(request.getIdUsuario());
        ticket.setIdCancha(request.getIdCancha());
        ticket.setTipoIncidente(request.getTipoIncidente().toUpperCase());
        ticket.setDescripcion(request.getDescripcion());
        ticket.setEstado("ABIERTO");
        ticket.setFechaCreacion(LocalDateTime.now());

        TicketModel guardado = ticketRepository.save(ticket);

        // Disparo síncrono al canal de notificaciones informando la apertura
      notificacionesClient.emitirAlertaTicket(
                "vecino_" + guardado.getIdUsuario() + "@municipalidad.cl",
                "Reporte Ingresado - Ticket ID: " + guardado.getId(),
                "Hemos recibido tu reporte sobre la cancha N°" + guardado.getIdCancha() + ". Un operador revisará el caso."
        ).subscribe();

        return mapearAResponse(guardado);
    }
    /**
     *  Resuelve un incidente y notifica de inmediato por red al usuario afectado
     */
    @Transactional
    public DtoTicketResponse resolverTicket(Long id, DtoActualizarTicketRequest request) {
        TicketModel ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("El ticket de soporte con ID " + id + " no existe en los registros."));

        ticket.setEstado(request.getNuevoEstado().toUpperCase());
        ticket.setComentariosAdmin(request.getComentariosAdmin());
        
        if ("RESUELTO".equals(ticket.getEstado())) {
            ticket.setFechaResolucion(LocalDateTime.now());
        }

        TicketModel actualizado = ticketRepository.save(ticket);

        // Notificación reactiva asíncrona tras la resolución
        notificacionesClient.emitirAlertaTicket(
                "vecino_" + actualizado.getIdUsuario() + "@municipalidad.cl",
                "Solución a tu Reporte Municipal - Ticket ID: " + actualizado.getId(),
                "Buenas noticias. Tu ticket ha cambiado a estado: " + actualizado.getEstado() + ". Resolución técnica: " + actualizado.getComentariosAdmin()
        ).subscribe();

        return mapearAResponse(actualizado);
    }

   private DtoTicketResponse mapearAResponse(TicketModel modelo) {
        DtoTicketResponse res = new DtoTicketResponse();
        res.setIdTicket(modelo.getId());
        res.setIdUsuario(modelo.getIdUsuario());
        res.setIdCancha(modelo.getIdCancha());
        res.setTipoIncidente(modelo.getTipoIncidente());
        res.setDescripcion(modelo.getDescripcion());
        res.setEstado(modelo.getEstado());
        res.setFechaCreacion(modelo.getFechaCreacion());
        res.setFechaResolucion(modelo.getFechaResolucion());
        res.setComentariosAdmin(modelo.getComentariosAdmin());
        return res;
    }
}