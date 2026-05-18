package cl.municipalidad.soporte.dto.request;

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
public class DtoCrearTicketRequest {

    @NotNull(message = "El ID de usuario es obligatorio.")
    @Min(value = 1, message = "El ID de usuario debe ser un código numérico válido.")
    private Long idUsuario;

    @NotNull(message = "El ID de la cancha afectada es obligatorio.")
    @Min(value = 1, message = "El ID de la cancha debe ser un código numérico válido.")
    private Integer idCancha;

    @NotBlank(message = "El tipo de incidente (INFRAESTRUCTURA, ILUMINACION, REEMBOLSO) es obligatorio.")
    private String tipoIncidente;

    @NotBlank(message = "Debe ingresar una descripción detallada del problema.")
    @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres.")
    private String descripcion;
}