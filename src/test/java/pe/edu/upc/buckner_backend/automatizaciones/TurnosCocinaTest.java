package pe.edu.upc.buckner_backend.automatizaciones;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Turno diario de cocina: cada una conserva su día
class TurnosCocinaTest {

    private final ITurnoService tS = mock(ITurnoService.class);
    private final IUsersService uS = mock(IUsersService.class);
    private final IParticipacionActividadService paS = mock(IParticipacionActividadService.class);
    private final LocalDate lunes = LocalDate.now(AutomatizacionesRedBeca.LIMA).plusWeeks(2).with(DayOfWeek.MONDAY);
    private AutomatizacionesRedBeca auto;
    private Users luna, sofia, cami;

    @BeforeEach
    void preparar() {
        auto = new AutomatizacionesRedBeca(null, null, null, null, null, null, null, tS, null, null, uS, paS, null, null);
        luna = usuaria(1L, "Luna");
        sofia = usuaria(2L, "Sofía");
        cami = usuaria(3L, "Camila");
    }

    @Test
    @DisplayName("Cada chica conserva su día de la semana")
    void conservaSuDia() {
        participan(luna, sofia, cami);
        anterior(Map.of(DayOfWeek.MONDAY, luna, DayOfWeek.TUESDAY, sofia, DayOfWeek.WEDNESDAY, cami));
        assertEquals(Map.of(DayOfWeek.MONDAY, "Luna", DayOfWeek.TUESDAY, "Sofía", DayOfWeek.WEDNESDAY, "Camila"), generar());
    }

    @Test
    @DisplayName("Si una sale, su día pasa a quien no tiene día")
    void cubreAQuienSale() {
        participan(luna, cami);
        anterior(Map.of(DayOfWeek.MONDAY, luna, DayOfWeek.TUESDAY, sofia));
        assertEquals(Map.of(DayOfWeek.MONDAY, "Luna", DayOfWeek.TUESDAY, "Camila"), generar());
    }

    @Test
    @DisplayName("Una chica nueva recibe el primer día sin cocinera")
    void nuevaRecibeDiaLibre() {
        participan(luna, sofia, cami);
        anterior(Map.of(DayOfWeek.MONDAY, luna, DayOfWeek.WEDNESDAY, sofia));
        assertEquals(Map.of(DayOfWeek.MONDAY, "Luna", DayOfWeek.TUESDAY, "Camila", DayOfWeek.WEDNESDAY, "Sofía"), generar());
    }

    @Test
    @DisplayName("Si la semana ya está repartida, no se duplica; sin semana anterior no se inventa el orden")
    void noDuplicaNiInventa() {
        participan(luna);
        assertTrue(auto.generarTurnosCocina(lunes).get(0).contains("registra una primera semana"));
        when(tS.listarPorRangoFechas(lunes, lunes.plusDays(6))).thenReturn(List.of(turno(luna, lunes)));
        assertTrue(auto.generarTurnosCocina(lunes).isEmpty());
        verify(tS, never()).insert(any());
    }

    private Map<DayOfWeek, String> generar() {
        auto.generarTurnosCocina(lunes);
        ArgumentCaptor<Turno> c = ArgumentCaptor.forClass(Turno.class);
        verify(tS, atLeastOnce()).insert(c.capture());
        return c.getAllValues().stream().collect(Collectors.toMap(t -> t.getFechaProgramada().getDayOfWeek(), t -> t.getUser().getApodo()));
    }

    private void anterior(Map<DayOfWeek, Users> dias) {
        LocalDate antes = lunes.minusWeeks(1);
        List<Turno> l = dias.entrySet().stream().map(e -> turno(e.getValue(), antes.with(e.getKey()))).toList();
        when(tS.listarPorRangoFechas(antes, antes.plusDays(6))).thenReturn(l);
    }

    private void participan(Users... us) {
        when(uS.list()).thenReturn(List.of(us));
        when(paS.listarActivasPorActividad("COCINA")).thenReturn(Arrays.stream(us).map(u -> {
            ParticipacionActividad p = new ParticipacionActividad();
            p.setUser(u);
            return p;
        }).toList());
    }

    private Turno turno(Users u, LocalDate f) {
        Turno t = new Turno();
        t.setUser(u);
        t.setTipoActividad("COCINA");
        t.setEstado("PENDIENTE");
        t.setFechaProgramada(f);
        return t;
    }

    private Users usuaria(Long id, String apodo) {
        Users u = new Users();
        u.setId(id);
        u.setApodo(apodo);
        u.setEnabled(true);
        u.setFechaIngreso(LocalDate.of(2025, 1, id.intValue()));
        return u;
    }
}
