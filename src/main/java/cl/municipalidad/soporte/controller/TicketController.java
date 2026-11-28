package cl.municipalidad.soporte.controller;

import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/soporte")
@RequiredArgsConstructor
@Tag(name = "Controlador de Soporte", description = "Endpoints globales para el levantamiento, seguimiento y resolución técnica de incidentes en canchas municipales.")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/tickets/{id}")
    public TicketService.Conversacion detalle(@PathVariable Long id, org.springframework.security.core.Authentication auth) {
        return ticketService.conversacion(id, titular(auth));
    }

    @GetMapping("/admin/tickets/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TicketService.Conversacion detalleAdmin(@PathVariable Long id) {
        return ticketService.conversacion(id, null);
    }

    @PostMapping("/tickets/{id}/mensajes")
    public TicketService.Conversacion responder(@PathVariable Long id, org.springframework.security.core.Authentication auth,
                                                  @Valid @RequestBody Mensaje mensaje) {
        return ticketService.responder(id, titular(auth), mensaje.texto());
    }

    @PostMapping("/admin/tickets/{id}/mensajes")
    @PreAuthorize("hasRole('ADMIN')")
    public TicketService.Conversacion responderAdmin(@PathVariable Long id, @Valid @RequestBody Mensaje mensaje) {
        return ticketService.responder(id, null, mensaje.texto());
    }

    @PutMapping("/tickets/{id}/cerrar")
    public TicketService.Conversacion cerrar(@PathVariable Long id, org.springframework.security.core.Authentication auth) {
        return ticketService.cerrar(id, titular(auth));
    }

    @PutMapping("/admin/tickets/{id}/cerrar")
    @PreAuthorize("hasRole('ADMIN')")
    public TicketService.Conversacion cerrarAdmin(@PathVariable Long id) {
        return ticketService.cerrar(id, null);
    }

    private Long titular(org.springframework.security.core.Authentication auth) {
        if (auth != null && auth.getDetails() instanceof Long usuario) return usuario;
        throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
    }

    public record Mensaje(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 2000) String texto) {}

    @GetMapping("/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public java.util.List<DtoTicketResponse> listarIncidentes() {
        return ticketService.listarTickets();
    }

    @GetMapping("/tickets/usuario/{usuario}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and authentication.details == #p0)")
    public java.util.List<DtoTicketResponse> listarIncidentesPropios(@PathVariable Long usuario) {
        return ticketService.listarTicketsDeUsuario(usuario);
    }

    @PostMapping("/tickets")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and authentication.details == #p0.idUsuario)")
    @Operation(
        summary = "Abrir un nuevo Ticket de Incidente",
        description = "Permite a los vecinos autorizados o administradores reportar fallas de infraestructura, iluminación o solicitudes de reembolso asociadas a una cancha."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ticket creado con éxito e inicio de alerta remota.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DtoTicketResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o formato incorrecto.", content = @Content),
        @ApiResponse(responseCode = "401", description = "No autorizado, el token JWT falta o es inválido.", content = @Content)
    })
    public ResponseEntity<DtoTicketResponse> crearIncidente(
            @Valid @RequestBody DtoCrearTicketRequest request) {
        return ResponseEntity.ok(ticketService.abrirTicket(request));
    }

    @PutMapping("/tickets/{id}/resolver")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Gestionar y resolver un Ticket",
        description = "Acceso exclusivo de Administradores (Mesa de Ayuda Municipal) para actualizar el estado del ticket (EN_PROCESO, RESUELTO) y adjuntar comentarios técnicos."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ticket actualizado y notificado al vecino por red de forma exitosa.",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DtoTicketResponse.class))),
        @ApiResponse(responseCode = "400", description = "Estado inválido o comentarios en blanco.", content = @Content),
        @ApiResponse(responseCode = "401", description = "Token inválido.", content = @Content),
        @ApiResponse(responseCode = "403", description = "Acceso denegado, se requiere rol de ADMINISTRADOR.", content = @Content),
        @ApiResponse(responseCode = "404", description = "El ID del ticket ingresado no existe en la base de datos.", content = @Content)
    })
    public ResponseEntity<DtoTicketResponse> gestionarIncidente(
            @Parameter(description = "ID único del ticket a modificar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody DtoActualizarTicketRequest request) {
        return ResponseEntity.ok(ticketService.resolverTicket(id, request));
    }
}