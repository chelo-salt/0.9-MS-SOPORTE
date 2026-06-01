package cl.municipalidad.soporte.controller;

import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/soporte")
@RequiredArgsConstructor 
public class TicketController {

    private final TicketService ticketService;

    /**
     * 🎫 Endpoint para ingresar un nuevo reclamo o problema de infraestructura
     */
    @PostMapping("/tickets")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<DtoTicketResponse> crearIncidente(
            @Valid @RequestBody DtoCrearTicketRequest request) {
        return ResponseEntity.ok(ticketService.abrirTicket(request));
    }

    /**
     * 🔧 Endpoint para que los operadores municipales modifiquen y cierren el caso
     */
    @PutMapping("/tickets/{id}/resolver")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DtoTicketResponse> gestionarIncidente(
            @PathVariable Long id,
            @Valid @RequestBody DtoActualizarTicketRequest request) {
        return ResponseEntity.ok(ticketService.resolverTicket(id, request));
    }
}