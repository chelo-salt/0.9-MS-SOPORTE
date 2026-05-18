package cl.municipalidad.soporte.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DtoTicketResponse {
    private Long idTicket;
    private Long idUsuario;
    private Integer idCancha;
    private String tipoIncidente;
    private String descripcion;
    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaResolucion;
    private String comentariosAdmin;
}