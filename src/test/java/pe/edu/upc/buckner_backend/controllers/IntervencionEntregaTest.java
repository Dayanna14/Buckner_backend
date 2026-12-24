package pe.edu.upc.buckner_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import pe.edu.upc.buckner_backend.dtos.EntregaLimpiezaDTO;
import pe.edu.upc.buckner_backend.dtos.IntervencionEntregaDTO;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;
import pe.edu.upc.buckner_backend.entities.Turno;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Desacuerdos de limpieza: la decisión de la administración cierra el caso y les avisa a las dos
class IntervencionEntregaTest {

    private final IEntregaLimpiezaService eS = mock(IEntregaLimpiezaService.class);
    private final ITurnoService tS = mock(ITurnoService.class);
    private final IUsersService uS = mock(IUsersService.class);
    private final INotificacionService nS = mock(INotificacionService.class);
    private final UsuariaActual actual = mock(UsuariaActual.class);
    private EntregaLimpiezaController c;
    private EntregaLimpieza entrega;
    private Users luna, sofia;

    @BeforeEach
    void preparar() {
        c = new EntregaLimpiezaController(eS, tS, uS, new ModelMapper(), mock(IItemRevisionZonaService.class), mock(IRevisionItemService.class),
                mock(IExcepcionTurnoService.class), mock(IGrupoLimpiezaZonaService.class), actual, nS, mock(IHistorialEntregaService.class));
        ReflectionTestUtils.setField(c, "diasCorreccion", 7);
        luna = usuaria(1L, "Luna");
        sofia = usuaria(2L, "Sofía");
        Turno t = new Turno();
        t.setIdTurno(10L);
        t.setUser(luna);
        t.setTipoActividad("LIMPIEZA");
        t.setFechaProgramada(LocalDate.now());
        entrega = new EntregaLimpieza();
        entrega.setIdEntrega(5L);
        entrega.setTurno(t);
        entrega.setRevisora(sofia);
        entrega.setUrlEvidencia("https://foto");
        entrega.setEstadoRevision("OBSERVADA");
        entrega.setFechaEntrega(LocalDateTime.now().minusDays(1));
        entrega.setFechaRevision(LocalDateTime.now().minusHours(5));
        when(eS.listId(5L)).thenReturn(Optional.of(entrega));
        when(tS.listId(10L)).thenReturn(Optional.of(t));
        when(uS.listId(2L)).thenReturn(Optional.of(sofia));
        when(actual.obtener()).thenReturn(Optional.of(usuaria(9L, "Rosa")));
    }

    @Test
    @DisplayName("«Que la corrija» deja la entrega lista para corregir, con plazo, y avisa a las dos")
    void nuevaCorreccion() {
        c.intervenir(decision("NUEVA_CORRECCION", 2));
        assertEquals("OBSERVADA", entrega.getEstadoRevision());
        assertEquals("NUEVA_CORRECCION", entrega.getDecisionAdmin());
        assertTrue(entrega.getFechaRevision().isAfter(entrega.getFechaEntrega()));
        assertEquals(entrega.getFechaRevision().plusDays(2), entrega.getFechaLimiteCorreccion());
        verify(nS).notificar(eq(luna), eq("ENTREGA"), contains("nuevo plazo"), eq(5L));
        verify(nS).notificar(eq(sofia), eq("ENTREGA"), contains("la vuelves a revisar"), eq(5L));
    }

    @Test
    @DisplayName("«Mantener el rechazo» cierra el caso sin plazo y avisa a las dos")
    void mantenerRechazo() {
        c.intervenir(decision("MANTENER_RECHAZO", null));
        assertEquals("RECHAZADA", entrega.getEstadoRevision());
        assertEquals("MANTENER_RECHAZO", entrega.getDecisionAdmin());
        assertNull(entrega.getFechaLimiteCorreccion());
        verify(nS).notificar(eq(luna), eq("ENTREGA"), contains("mantuvo el rechazo"), eq(5L));
        verify(nS).notificar(eq(sofia), eq("ENTREGA"), contains("mantuvo el rechazo"), eq(5L));
    }

    @Test
    @DisplayName("Si no había revisora, solo avisa a la responsable")
    void sinRevisora() {
        entrega.setRevisora(null);
        c.intervenir(decision("ACEPTAR", null));
        assertEquals("ACEPTADA", entrega.getEstadoRevision());
        verify(nS, times(1)).notificar(any(), anyString(), anyString(), any());
    }

    @Test
    @DisplayName("Pedir otra corrección lo hace la revisora y abre de nuevo el caso; la responsable no puede")
    void otraCorreccion() {
        entrega.setDecisionAdmin("NUEVA_CORRECCION");
        EntregaLimpiezaDTO dto = new ModelMapper().map(entrega, EntregaLimpiezaDTO.class);
        dto.setIdTurno(10L);
        dto.setIdRevisora(2L);
        dto.setFechaRevision(LocalDateTime.now());
        dto.setFechaLimiteCorreccion(LocalDateTime.now().plusDays(1));
        doThrow(new AccessDeniedException("no")).when(actual).exigir(eq(sofia), anyString());
        assertThrows(AccessDeniedException.class, () -> c.actualizar(dto));
        assertEquals("NUEVA_CORRECCION", entrega.getDecisionAdmin());

        doNothing().when(actual).exigir(eq(sofia), anyString());
        c.actualizar(dto);
        assertNull(entrega.getDecisionAdmin());
        assertEquals(dto.getFechaLimiteCorreccion(), entrega.getFechaLimiteCorreccion());
        verify(actual, never()).exigir(eq(luna), anyString());
    }

    private IntervencionEntregaDTO decision(String d, Integer dias) {
        IntervencionEntregaDTO x = new IntervencionEntregaDTO();
        x.setIdEntrega(5L);
        x.setDecision(d);
        x.setObservacion("Falta limpiar los rieles");
        x.setDiasAdicionales(dias);
        return x;
    }

    private Users usuaria(Long id, String apodo) {
        Users u = new Users();
        u.setId(id);
        u.setApodo(apodo);
        return u;
    }
}
