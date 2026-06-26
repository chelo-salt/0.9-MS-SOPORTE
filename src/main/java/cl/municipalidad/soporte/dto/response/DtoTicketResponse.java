package cl.municipalidad.soporte.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "DtoTicketResponse", description = "Representación detallada con el estado actual del ticket de soporte")
public class DtoTicketResponse {

    @Schema(description = "ID numérico auto-incremental del ticket en la base de datos", example = "1024")
    private Long idTicket;

    @Schema(description = "ID del usuario propietario del reporte", example = "45")
    private Long idUsuario;

    @Schema(description = "ID de la cancha asociada al incidente", example = "3")
    private Integer idCancha;

    @Schema(description = "Tipo de incidente clasificado", example = "INFRAESTRUCTURA")
    private String tipoIncidente;

    @Schema(description = "Descripción original ingresada por el solicitante", example = "La malla perimetral de la cancha 3 se encuentra rota en el sector sur...")
    private String descripcion;

    @Schema(description = "Estado actual del ciclo de vida del incidente", example = "RESUELTO")
    private String estado;

    @Schema(description = "Fecha y hora exacta de apertura del ticket", example = "2026-06-25T14:30:00")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha y hora en que el operador municipal resolvió o modificó el caso por última vez", example = "2026-06-25T16:15:00")
    private LocalDateTime fechaResolucion;

    @Schema(description = "Historial o comentarios de resolución del administrador municipal", example = "Se envía equipo técnico a terreno para soldar y tensar la malla...")
    private String comentariosAdmin;
}