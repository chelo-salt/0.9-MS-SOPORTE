package cl.municipalidad.soporte.service;

import cl.municipalidad.soporte.client.NotificacionesClient;
import cl.municipalidad.soporte.dto.request.DtoActualizarTicketRequest;
import cl.municipalidad.soporte.dto.request.DtoCrearTicketRequest;
import cl.municipalidad.soporte.dto.response.DtoTicketResponse;
import cl.municipalidad.soporte.model.TicketModel;
import cl.municipalidad.soporte.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

    @Test
    void propietarioYAdministradorCompartenLaConversacionHastaCerrar() {
        when(ticketRepository.bloquear(1L)).thenReturn(Optional.of(ticketBase));
        var vecino = ticketService.responder(1L, 10L, "La luz sigue apagada");
        assertThat(vecino.mensajes().getFirst().administrador()).isFalse();
        var admin = ticketService.responder(1L, null, "Vamos a revisar la luminaria");
        assertThat(admin.mensajes()).hasSize(2);
        assertThat(admin.mensajes().getLast().administrador()).isTrue();
        assertThatThrownBy(() -> ticketService.cerrar(1L, 11L))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        assertThat(ticketService.cerrar(1L, 10L).ticket().getEstado()).isEqualTo("RESUELTO");
        assertThatThrownBy(() -> ticketService.responder(1L, null, "Mensaje posterior"))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
    }

    @BeforeEach
    void setUp() {
        crearRequest = new DtoCrearTicketRequest(10L, 1, "INFRAESTRUCTURA", "Foco quemado en multicancha");
        actualizarRequest = new DtoActualizarTicketRequest("RESUELTO", "Foco cambiado exitosamente por personal municipal");

        ticketBase = new TicketModel();
        ticketBase.setId(1L);
        ticketBase.setIdUsuario(10L);
        ticketBase.setIdCancha(1);
        ticketBase.setTipoIncidente("INFRAESTRUCTURA");
        ticketBase.setDescripcion("Foco quemado en multicancha");
        ticketBase.setEstado("ABIERTO");
        ticketBase.setFechaCreacion(LocalDateTime.now());
    }

    @Test
    @DisplayName("Debe abrir un ticket de soporte con estado ABIERTO y emitir alerta remota")
    void abrirTicket_DebeCrearTicketYEnviarNotificacionExitosamente() {

        when(ticketRepository.save(any(TicketModel.class))).thenReturn(ticketBase);
        when(notificacionesClient.emitirAlertaTicket(anyString(), anyString(), anyString())).thenReturn(Mono.empty());


        DtoTicketResponse respuesta = ticketService.abrirTicket(crearRequest);


        assertThat(respuesta).isNotNull();
        assertThat(respuesta.getIdTicket()).isEqualTo(1L);
        assertThat(respuesta.getEstado()).isEqualTo("ABIERTO");
        
        verify(ticketRepository, times(1)).save(any(TicketModel.class));
        verify(notificacionesClient, times(1)).emitirAlertaTicket(eq("vecino_10@municipalidad.cl"), anyString(), anyString());
    }

    @Test
    @DisplayName("Debe resolver un ticket asignando estado RESUELTO y estampa de fecha de cierre")
    void resolverTicket_CuandoEstadoEsResuelto_DebeAsignarFechaResolucionYComentarios() {

        when(ticketRepository.bloquear(1L)).thenReturn(Optional.of(ticketBase));
        when(ticketRepository.save(any(TicketModel.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(notificacionesClient.emitirAlertaTicket(anyString(), anyString(), anyString())).thenReturn(Mono.empty());


        DtoTicketResponse respuesta = ticketService.resolverTicket(1L, actualizarRequest);


        assertThat(respuesta).isNotNull();
        assertThat(respuesta.getEstado()).isEqualTo("RESUELTO");
        assertThat(respuesta.getFechaResolucion()).isNotNull();
        assertThat(respuesta.getComentariosAdmin()).isEqualTo("Foco cambiado exitosamente por personal municipal");

        verify(ticketRepository).save(ticketCaptor.capture());
        TicketModel capturado = ticketCaptor.getValue();
        assertThat(capturado.getFechaResolucion()).isNotNull();
    }

    @Test
    @DisplayName("Debe procesar estados transicionales intermedios sin asignar fecha de cierre")
    void resolverTicket_CuandoEstadoEsEnProceso_NoDebeAsignarFechaResolucion() {

        actualizarRequest.setNuevoEstado("EN_PROCESO");
        when(ticketRepository.bloquear(1L)).thenReturn(Optional.of(ticketBase));
        when(ticketRepository.save(any(TicketModel.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(notificacionesClient.emitirAlertaTicket(anyString(), anyString(), anyString())).thenReturn(Mono.empty());


        DtoTicketResponse respuesta = ticketService.resolverTicket(1L, actualizarRequest);


        assertThat(respuesta.getEstado()).isEqualTo("EN_PROCESO");
        assertThat(respuesta.getFechaResolucion()).isNull();

        verify(ticketRepository).save(ticketCaptor.capture());
        TicketModel capturado = ticketCaptor.getValue();
        assertThat(capturado.getFechaResolucion()).isNull();
    }

    @Test
    @DisplayName("Debe lanzar una excepción controlada si el ID del ticket solicitado no existe")
    void resolverTicket_CuandoTicketNoExiste_DebeLanzarExcepcion() {

        when(ticketRepository.bloquear(99L)).thenReturn(Optional.empty());


        assertThatThrownBy(() -> ticketService.resolverTicket(99L, actualizarRequest))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("El ticket de soporte con ID 99 no existe en los registros.");

        verify(ticketRepository, never()).save(any());
        verify(notificacionesClient, never()).emitirAlertaTicket(anyString(), anyString(), anyString());
    }
}