package cl.municipalidad.soporte.repository;

import cl.municipalidad.soporte.model.TicketModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<TicketModel, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from TicketModel t where t.id = :id")
    java.util.Optional<TicketModel> bloquear(@org.springframework.data.repository.query.Param("id") Long id);

    // Permite buscar todos los problemas activos filtrados por su estado (ej: buscar todos los "ABIERTO")
    List<TicketModel> findByEstado(String estado);
    
    // Historial de tickets de un usuario específico
    List<TicketModel> findByIdUsuario(Long idUsuario);
}