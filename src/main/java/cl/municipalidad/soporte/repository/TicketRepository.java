package cl.municipalidad.soporte.repository;

import cl.municipalidad.soporte.model.TicketModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<TicketModel, Long> {
    // Permite buscar todos los problemas activos filtrados por su estado (ej: buscar todos los "ABIERTO")
    List<TicketModel> findByEstado(String estado);
    
    // Historial de tickets de un usuario específico
    List<TicketModel> findByIdUsuario(Long idUsuario);
}