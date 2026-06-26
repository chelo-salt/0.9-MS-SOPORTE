package cl.municipalidad.soporte.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "DtoActualizarTicketRequest", description = "Payload utilizado por los administradores para modificar el estado y registrar el cierre de un caso")
public class DtoActualizarTicketRequest {

    @Schema(
        description = "Nuevo estado de la gestión del ticket", 
        example = "RESUELTO", 
        allowableValues = {"EN_PROCESO", "RESUELTO"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El nuevo estado (EN_PROCESO, RESUELTO) es obligatorio.")
    private String nuevoEstado;

    @Schema(
        description = "Bitácora técnica, comentarios o justificación de la solución aplicada en terreno", 
        example = "Se envía equipo técnico a terreno para soldar y tensar la malla perimetral. Caso cerrado exitosamente.",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Debe ingresar los comentarios o solución técnica del incidente.")
    private String comentariosAdmin;
}