package cl.municipalidad.soporte.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DtoActualizarTicketRequest {

    @NotBlank(message = "El nuevo estado (EN_PROCESO, RESUELTO) es obligatorio.")
    private String nuevoEstado;

    @NotBlank(message = "Debe ingresar los comentarios o solución técnica del incidente.")
    private String comentariosAdmin;
}