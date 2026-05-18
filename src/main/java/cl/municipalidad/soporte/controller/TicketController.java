package cl.municipalidad.soporte.controller;

import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/soporte")
@RequiredArgsConstructor // 🚀 Lombok inyecta el TicketService por constructor
public class TicketController {

    private final TicketService ticketService;

    /**
     * 🎫 Endpoint para ingresar un nuevo reclamo o problema de infraestructura
     */
    @PostMapping("/tickets")
    public ResponseEntity<DtoTicketResponse> crearIncidente(
            @Valid @RequestBody DtoCrearTicketRequest request) {
        
        DtoTicketResponse response = ticketService.abrirTicket(request);
        return ResponseEntity.ok(response);
    }

    /**
     * 🔧 Endpoint para que los operadores municipales modifiquen y cierren el caso
     */
    @PutMapping("/tickets/{id}/resolver")
    public ResponseEntity<DtoTicketResponse> gestionarIncidente(
            @PathVariable Long id,
            @Valid @RequestBody DtoActualizarTicketRequest request) {
        
        DtoTicketResponse response = ticketService.resolverTicket(id, request);
        return ResponseEntity.ok(response);
    }
}