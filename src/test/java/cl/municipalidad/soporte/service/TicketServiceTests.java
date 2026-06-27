package cl.municipalidad.soporte.service;

import cl.municipalidad.soporte.client.NotificacionesClient;
import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.model.TicketModel;
import cl.municipalidad.soporte.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private NotificacionesClient notificacionesClient;

    @InjectMocks
    private TicketService ticketService;

    @Captor
    private ArgumentCaptor<TicketModel> ticketCaptor;

    private DtoCrearTicketRequest crearRequest;
    private DtoActualizarTicketRequest actualizarRequest;
    private TicketModel ticketBase;

    @BeforeEach
    void setUp() {
        crearRequest = new DtoCrearTicketRequest(10L, 1, "INFRAESTRUCTURA", "Foco quemado");
        actualizarRequest = new DtoActualizarTicketRequest("RESUELTO", "Foco cambiado exitosamente");

        ticketBase = new TicketModel();
        ticketBase.setId(1L);
        ticketBase.setIdUsuario(10L);
        ticketBase.setIdCancha(1);
        ticketBase.setTipoIncidente("INFRAESTRUCTURA");
        ticketBase.setDescripcion("Foco quemado");
        ticketBase.setEstado("ABIERTO");
        ticketBase.setFechaCreacion(LocalDateTime.now());
    }

    // TEST 1: Happy Path - Crear Ticket
    @Test
    void abrirTicket_DebeCrearTicketYEnviarNotificacionExitosamente() {
        when(ticketRepository.save(any(TicketModel.class))).thenReturn(ticketBase);
        when(notificacionesClient.emitirAlertaTicket(anyString(), anyString(), anyString())).thenReturn(Mono.empty());

        DtoTicketResponse response = ticketService.abrirTicket(crearRequest);

        assertThat(response).isNotNull();
        assertThat(response.getEstado()).isEqualTo("ABIERTO");
        verify(ticketRepository, times(1)).save(any(TicketModel.class));
        verify(notificacionesClient, times(1)).emitirAlertaTicket(anyString(), anyString(), anyString());
    }

    // TEST 2: Lógica Interna - Validar valores por defecto al crear
    @Test
    void abrirTicket_DebeAsignarEstadoAbiertoYFechaCreacionAntesDeGuardar() {
        when(ticketRepository.save(any(TicketModel.class))).thenReturn(ticketBase);
        when(notificacionesClient.emitirAlertaTicket(anyString(), anyString(), anyString())).thenReturn(Mono.empty());

        ticketService.abrirTicket(crearRequest);


        verify(ticketRepository).save(ticketCaptor.capture());
        TicketModel guardado = ticketCaptor.getValue();

        assertThat(guardado.getEstado()).isEqualTo("ABIERTO");
        assertThat(guardado.getFechaCreacion()).isNotNull();
        assertThat(guardado.getFechaResolucion()).isNull();
    }

    // TEST 3: Happy Path - Resolver Ticket (Asignar fecha de resolución)
    @Test
    void resolverTicket_CuandoEstadoEsResuelto_DebeAsignarFechaResolucion() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticketBase));
        
        TicketModel ticketResuelto = new TicketModel();
        ticketResuelto.setId(1L);
        ticketResuelto.setEstado("RESUELTO");
        ticketResuelto.setComentariosAdmin("Foco cambiado exitosamente");
        ticketResuelto.setFechaResolucion(LocalDateTime.now());

        when(ticketRepository.save(any(TicketModel.class))).thenReturn(ticketResuelto);
        when(notificacionesClient.emitirAlertaTicket(anyString(), anyString(), anyString())).thenReturn(Mono.empty());

        DtoTicketResponse response = ticketService.resolverTicket(1L, actualizarRequest);

        assertThat(response.getEstado()).isEqualTo("RESUELTO");
        assertThat(response.getComentariosAdmin()).isEqualTo("Foco cambiado exitosamente");
        assertThat(response.getFechaResolucion()).isNotNull();
    }

    // TEST 4: Cambio de estado intermedio (EN_PROCESO no debe cerrar el ticket)
    @Test
    void resolverTicket_CuandoEstadoEsEnProceso_NoDebeAsignarFechaResolucion() {
        actualizarRequest.setNuevoEstado("EN_PROCESO");
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticketBase));
        
        when(ticketRepository.save(any(TicketModel.class))).thenAnswer(i -> i.getArgument(0)); 
        when(notificacionesClient.emitirAlertaTicket(anyString(), anyString(), anyString())).thenReturn(Mono.empty());

        ticketService.resolverTicket(1L, actualizarRequest);

        verify(ticketRepository).save(ticketCaptor.capture());
        TicketModel ticketActualizado = ticketCaptor.getValue();

        assertThat(ticketActualizado.getEstado()).isEqualTo("EN_PROCESO");
        assertThat(ticketActualizado.getFechaResolucion()).isNull();
    }

    // TEST 5: Manejo de Excepciones (Ticket inexistente)
    @Test
    void resolverTicket_CuandoTicketNoExiste_DebeLanzarExcepcion() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.resolverTicket(99L, actualizarRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("El ticket de soporte con ID 99 no existe en los registros."); 

        verify(ticketRepository, never()).save(any());
        verify(notificacionesClient, never()).emitirAlertaTicket(anyString(), anyString(), anyString());
    }
}