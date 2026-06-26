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
@Schema(name = "DtoCrearTicketRequest", description = "Parámetros requeridos para el ingreso de un nuevo incidente en la plataforma de soporte")
public class DtoCrearTicketRequest {

    @Schema(description = "Identificador numérico del ciudadano o funcionario que reporta", example = "45", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "El ID de usuario es obligatorio.")
    @Min(value = 1, message = "El ID de usuario debe ser un código numérico válido.")
    private Long idUsuario;

    @Schema(description = "Identificador único de la cancha municipal donde ocurre el problema", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "El ID de la cancha afectada es obligatorio.")
    @Min(value = 1, message = "El ID de la cancha debe ser un código numérico válido.")
    private Integer idCancha;

    @Schema(
        description = "Categoría o tipología del incidente", 
        example = "INFRAESTRUCTURA", 
        allowableValues = {"INFRAESTRUCTURA", "ILUMINACION", "REEMBOLSO"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "El tipo de incidente (INFRAESTRUCTURA, ILUMINACION, REEMBOLSO) es obligatorio.")
    private String tipoIncidente;

    @Schema(
        description = "Descripción detallada del problema técnico o reclamo detectado", 
        example = "La malla perimetral de la cancha 3 se encuentra rota en el sector sur, permitiendo que el balón salga hacia la calle.",
        minLength = 10,
        maxLength = 500,
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Debe ingresar una descripción detallada del problema.")
    @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres.")
    private String descripcion;
}