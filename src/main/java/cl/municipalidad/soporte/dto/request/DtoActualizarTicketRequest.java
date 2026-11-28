package cl.municipalidad.soporte.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Modelo de datos requerido por el administrador para gestionar o cambiar el estado de un ticket")
public class DtoActualizarTicketRequest {

    @Schema(description = "Nuevo estado de la etapa de soporte", example = "RESUELTO", allowableValues = {"EN_PROCESO", "RESUELTO"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "El nuevo estado (EN_PROCESO, RESUELTO) es obligatorio.")
    @jakarta.validation.constraints.Pattern(regexp = "EN_PROCESO|RESUELTO")
    private String nuevoEstado;

    @Schema(description = "Comentarios técnicos o solución aplicada por el operador municipal", example = "Se procedió al reemplazo de la ampolleta halógena de 400W por un foco LED nuevo. Cancha operativa.", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Debe ingresar los comentarios o solución técnica del incidente.")
    @jakarta.validation.constraints.Size(max = 255)
    private String comentariosAdmin;
}