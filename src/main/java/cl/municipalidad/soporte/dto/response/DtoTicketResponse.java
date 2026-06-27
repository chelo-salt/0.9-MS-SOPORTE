package cl.municipalidad.soporte.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Respuesta unificada con la información completa del ticket de soporte")
public class DtoTicketResponse {

    @Schema(description = "ID correlativo autogenerado del ticket de soporte", example = "1")
    private Long idTicket;

    @Schema(description = "ID del usuario o vecino propietario del ticket", example = "1045")
    private Long idUsuario;

    @Schema(description = "ID de la cancha afectada", example = "3")
    private Integer idCancha;

    @Schema(description = "Tipo de incidente clasificado", example = "ILUMINACION")
    private String tipoIncidente;

    @Schema(description = "Descripción del problema reportado originalmente", example = "El foco led de la esquina nororiente parpadea...")
    private String descripcion;

    @Schema(description = "Estado actual del ciclo de vida del ticket", example = "RESUELTO")
    private String estado;

    @Schema(description = "Fecha y hora exacta en la que se abrió el ticket en el sistema", example = "2026-06-25T14:30:00")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha y hora en la que el operador marcó el ticket como RESUELTO (Null si sigue en proceso)", example = "2026-06-25T16:15:22")
    private LocalDateTime fechaResolucion;

    @Schema(description = "Resolución o comentarios añadidos por el administrador", example = "Se procedió al reemplazo de la ampolleta...")
    private String comentariosAdmin;
}