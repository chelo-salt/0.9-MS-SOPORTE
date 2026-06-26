package cl.municipalidad.soporte.controller;

import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody; // Importación correcta de OpenAPI para documentación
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
@Tag(name = "🎫 Gestión de Tickets", description = "Controlador para el ingreso de reclamos y resolución de incidentes de infraestructura municipal")
@SecurityRequirement(name = "Bearer Authentication")
public class TicketController {

    private final TicketService ticketService;

    /**
     * 🎫 Endpoint para ingresar un nuevo reclamo o problema de infraestructura
     */
    @Operation(
        summary = "Crear un nuevo ticket de incidente",
        description = "Permite a los ciudadanos o personal municipal reportar un problema. Requiere rol USER o ADMIN."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Ticket creado exitosamente",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DtoTicketResponse.class))
        ),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o DTO mal formado"),
        @ApiResponse(responseCode = "401", description = "No autorizado - Token JWT faltante o inválido"),
        @ApiResponse(responseCode = "403", description = "Prohibido - No cuenta con los roles requeridos")
    })
    @PostMapping("/tickets")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<DtoTicketResponse> crearIncidente(
            // Anotación de Swagger (v3) para documentar las propiedades y ejemplos del payload
            @RequestBody(
                description = "Payload con la información detallada para registrar el incidente municipal",
                required = true,
                content = @Content(schema = @Schema(implementation = DtoCrearTicketRequest.class))
            )
            // Anotación nativa de Spring con ruta explícita para capturar el JSON del cuerpo HTTP
            @Valid @org.springframework.web.bind.annotation.RequestBody DtoCrearTicketRequest request) {
        return ResponseEntity.ok(ticketService.abrirTicket(request));
    }

    /**
     * 🔧 Endpoint para que los operadores municipales modifiquen y cierren el caso
     */
    @Operation(
        summary = "Resolver o actualizar un ticket existente",
        description = "Permite a los operadores con rol ADMIN cambiar el estado de un caso y registrar las soluciones aplicadas."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200", 
            description = "Ticket actualizado y gestionado correctamente",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = DtoTicketResponse.class))
        ),
        @ApiResponse(responseCode = "400", description = "ID inválido o cuerpo de la petición con errores de validación"),
        @ApiResponse(responseCode = "401", description = "No autorizado"),
        @ApiResponse(responseCode = "403", description = "Prohibido - Operación exclusiva para administradores"),
        @ApiResponse(responseCode = "404", description = "El ID del ticket proporcionado no existe en la base de datos")
    })
    @PutMapping("/tickets/{id}/resolver")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DtoTicketResponse> gestionarIncidente(
            @Parameter(description = "ID numérico único del ticket a resolver", example = "1")
            @PathVariable Long id,
            // Anotación de Swagger (v3) para documentar el payload de actualización en la interfaz
            @RequestBody(
                description = "Datos de resolución y cierre del caso técnico",
                required = true,
                content = @Content(schema = @Schema(implementation = DtoActualizarTicketRequest.class))
            )
            // Anotación nativa de Spring para procesar el cuerpo de la solicitud
            @Valid @org.springframework.web.bind.annotation.RequestBody DtoActualizarTicketRequest request) {
        return ResponseEntity.ok(ticketService.resolverTicket(id, request));
    }
}