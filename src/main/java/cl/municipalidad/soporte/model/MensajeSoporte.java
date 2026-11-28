package cl.municipalidad.soporte.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDateTime;

@Embeddable
public record MensajeSoporte(boolean administrador, LocalDateTime enviada, @Column(length = 2000) String texto) {}
