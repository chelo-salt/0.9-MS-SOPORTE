package cl.municipalidad.soporte.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Modelo de datos requerido para la apertura de un nuevo ticket de soporte municipal")
public class DtoCrearTicketRequest {

    @Schema(description = "ID único del vecino/usuario que reporta el incidente", example = "1045", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "El ID de usuario es obligatorio.")
    @Min(value = 1, message = "El ID de usuario debe ser un código numérico válido.")
    private Long idUsuario;

    @Schema(description = "ID de la cancha municipal donde ocurrió el problema", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "El ID de la cancha afectada es obligatorio.")
    @Min(value = 1, message = "El ID de la cancha debe ser un código numérico válido.")
    private Integer idCancha;

    @Schema(description = "Categoría o tipo de incidente reportado", example = "ILUMINACION", allowableValues = {"INFRAESTRUCTURA", "ILUMINACION", "REEMBOLSO"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "El tipo de incidente (INFRAESTRUCTURA, ILUMINACION, REEMBOLSO) es obligatorio.")
    private String tipoIncidente;

    @Schema(description = "Detalle o descripción del problema técnico o reclamo", example = "El foco led de la esquina nororiente parpadea y no alumbra bien la cancha.", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Debe ingresar una descripción detallada del problema.")
    @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres.")
    private String descripcion;
}