package cl.municipalidad.soporte.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets_soporte")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TicketModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idUsuario; // Vecino que reporta el problema

    @Column(nullable = false)
    private Integer idCancha; // Cancha donde ocurrió el incidente

    @Column(nullable = false)
    private String tipoIncidente; // Ej: "INFRAESTRUCTURA", "ILUMINACION", "REEMBOLSO"

    @Column(nullable = false, length = 500)
    private String descripcion; // Detalle del problema (foco quemado, malla rota, etc.)

    @Column(nullable = false)
    private String estado; // ABIERTO, EN_PROCESO, RESUELTO

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaResolucion;

    @ElementCollection
    @CollectionTable(name = "mensajes_soporte", joinColumns = @JoinColumn(name = "ticket_id"))
    @OrderColumn(name = "posicion")
    private java.util.List<MensajeSoporte> mensajes = new java.util.ArrayList<>();
    
    private String comentariosAdmin; // Respuesta dada por el operador municipal
}