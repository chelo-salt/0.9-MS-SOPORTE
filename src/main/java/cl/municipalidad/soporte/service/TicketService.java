package cl.municipalidad.soporte.service;

import cl.municipalidad.soporte.client.NotificacionesClient;
import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.model.TicketModel;
import cl.municipalidad.soporte.model.MensajeSoporte;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import cl.municipalidad.soporte.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final NotificacionesClient notificacionesClient;

    @Transactional(readOnly = true)
    public java.util.List<DtoTicketResponse> listarTickets() {
        return ticketRepository.findAll(org.springframework.data.domain.Sort.by("id").descending())
                .stream().map(this::mapearAResponse).toList();
    }

    @Transactional(readOnly = true)
    public java.util.List<DtoTicketResponse> listarTicketsDeUsuario(Long usuario) {
        return ticketRepository.findByIdUsuario(usuario).stream()
                .sorted(java.util.Comparator.comparing(TicketModel::getId).reversed())
                .map(this::mapearAResponse).toList();
    }

    public record Conversacion(DtoTicketResponse ticket, List<MensajeSoporte> mensajes) {}

    @Transactional(readOnly = true)
    public Conversacion conversacion(Long id, Long titular) {
        return detalle(ticketRepository.findById(id).filter(ticket -> autorizado(ticket, titular))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    @Transactional
    public Conversacion responder(Long id, Long titular, String texto) {
        var ticket = bloquear(id, titular);
        validarAbierto(ticket);
        agregarMensaje(ticket, titular == null, texto.trim());
        return detalle(ticket);
    }

    @Transactional
    public Conversacion cerrar(Long id, Long titular) {
        var ticket = bloquear(id, titular);
        if (!cerrado(ticket)) {
            ticket.setEstado("RESUELTO");
            ticket.setFechaResolucion(LocalDateTime.now());
        }
        return detalle(ticket);
    }

    private boolean cerrado(TicketModel ticket) {
        return "RESUELTO".equals(ticket.getEstado());
    }

    private void validarAbierto(TicketModel ticket) {
        if (cerrado(ticket)) throw new ResponseStatusException(HttpStatus.CONFLICT, "El ticket está cerrado.");
    }

    private boolean autorizado(TicketModel ticket, Long titular) {
        return titular == null || titular.equals(ticket.getIdUsuario());
    }

    private TicketModel bloquear(Long id, Long titular) {
        return ticketRepository.bloquear(id).filter(ticket -> autorizado(ticket, titular))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Conversacion detalle(TicketModel ticket) {
        return new Conversacion(mapearAResponse(ticket), List.copyOf(ticket.getMensajes()));
    }

    private void agregarMensaje(TicketModel ticket, boolean administrador, String texto) {
        if (ticket.getMensajes().isEmpty() && ticket.getComentariosAdmin() != null) {
            ticket.getMensajes().add(new MensajeSoporte(true, null, ticket.getComentariosAdmin()));
        }
        ticket.getMensajes().add(new MensajeSoporte(administrador, LocalDateTime.now(), texto));
    }

    /**
     * Abre un nuevo ticket de soporte y simula alerta remota.
     */
    @Transactional
    public DtoTicketResponse abrirTicket(DtoCrearTicketRequest request) {
        log.info("Iniciando la apertura de un nuevo ticket para el usuario ID: {}", request.getIdUsuario());
        
        TicketModel ticket = new TicketModel();
        ticket.setIdUsuario(request.getIdUsuario());
        ticket.setIdCancha(request.getIdCancha());
        ticket.setTipoIncidente(request.getTipoIncidente().toUpperCase());
        ticket.setDescripcion(request.getDescripcion());
        ticket.setEstado("ABIERTO");
        ticket.setFechaCreacion(LocalDateTime.now());

        log.debug("Mapeo inicial de Ticket listo para persistencia. Categoría: {}", ticket.getTipoIncidente());

        TicketModel guardado = ticketRepository.save(ticket);
        log.info("Ticket persistido con éxito en BD_SOPORTE. ID Asignado: {}", guardado.getId());

        log.debug("Disparando alerta asíncrona por red a ms-notificaciones para el usuario ID: {}", guardado.getIdUsuario());
        notificacionesClient.emitirAlertaTicket(
                "vecino_" + guardado.getIdUsuario() + "@municipalidad.cl",
                "Ingreso Correcto Reporte Municipal - Ticket ID: " + guardado.getId(),
                "Hola. Tu ticket ha sido ingresado en nuestros sistemas bajo la categoría: " + guardado.getTipoIncidente()
        ).subscribe();

        return mapearAResponse(guardado);
    }

    /**
     * Permite gestionar las fases intermedias y de resolución técnica del ticket.
     */
    @Transactional
    public DtoTicketResponse resolverTicket(Long id, DtoActualizarTicketRequest request) {
        log.info("Procesando actualización del Ticket ID: {}. Solicitando cambio al estado: {}", id, request.getNuevoEstado());

        TicketModel ticket = ticketRepository.bloquear(id)
                .orElseThrow(() -> {
                    log.error("Fallo crítico de negocio: El ticket de soporte con ID {} no existe en los registros.", id);
                    return new RuntimeException("El ticket de soporte con ID " + id + " no existe en los registros.");
                });

        validarAbierto(ticket);
        agregarMensaje(ticket, true, request.getComentariosAdmin().trim());
        String estadoAnterior = ticket.getEstado();
        ticket.setEstado(request.getNuevoEstado().toUpperCase());
        ticket.setComentariosAdmin(request.getComentariosAdmin());
        
        if ("RESUELTO".equals(ticket.getEstado())) {
            ticket.setFechaResolucion(LocalDateTime.now());
            log.info("Ticket ID: {} marcado formalmente como RESUELTO. Registrando marca temporal de cierre técnico.", id);
        } else {
            log.debug("Ticket ID: {} modificado en etapa transicional. Transición de estado: {} -> {}", id, estadoAnterior, ticket.getEstado());
        }

        TicketModel actualizado = ticketRepository.save(ticket);
        log.info("Cambios guardados con éxito para el Ticket ID: {}", actualizado.getId());

       
        log.debug("Enviando actualización de estado por red al propietario del ticket ID: {}", actualizado.getIdUsuario());
        notificacionesClient.emitirAlertaTicket(
                "vecino_" + actualizado.getIdUsuario() + "@municipalidad.cl",
                "Solución a tu Reporte Municipal - Ticket ID: " + actualizado.getId(),
                "Buenas noticias. Tu ticket ha cambiado a estado: " + actualizado.getEstado() + ". Resolución técnica: " + actualizado.getComentariosAdmin()
        ).subscribe();

        return mapearAResponse(actualizado);
    }

    /**
     * Mapeador interno para estructurar la entidad de base de datos a un DTO desacoplado.
     */
    private DtoTicketResponse mapearAResponse(TicketModel modelo) {
        log.debug("Transformando entidad TicketModel ID: {} a DtoTicketResponse de salida.", modelo.getId());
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