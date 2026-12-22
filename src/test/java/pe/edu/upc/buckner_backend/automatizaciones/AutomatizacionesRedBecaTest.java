package pe.edu.upc.buckner_backend.automatizaciones;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Pruebas unitarias de las tareas automáticas (sin base de datos: los servicios son simulados con Mockito)
class AutomatizacionesRedBecaTest {

    private IEntregaLimpiezaService eS;
    private IRevisionItemService riS;
    private IHistorialEntregaService heS;
    private INotificacionService nS;
    private IPeriodoDelegadaService pdS;
    private IRoleService rS;
    private IMenuSemanalService msS;
    private ITurnoService tS;
    private IGrupoLimpiezaService glS;
    private IGrupoLimpiezaZonaService glzS;
    private IUsersService uS;
    private IParticipacionActividadService paS;
    private IEgresoService egS;
    private IExcepcionTurnoService etS;
    private AutomatizacionesRedBeca auto;

    private Users luna, sofia, cami;
    private GrupoLimpieza g1, g2, g3;

    @BeforeEach
    void preparar() {
        eS = mock(IEntregaLimpiezaService.class);
        riS = mock(IRevisionItemService.class);
        heS = mock(IHistorialEntregaService.class);
        nS = mock(INotificacionService.class);
        pdS = mock(IPeriodoDelegadaService.class);
        rS = mock(IRoleService.class);
        msS = mock(IMenuSemanalService.class);
        tS = mock(ITurnoService.class);
        glS = mock(IGrupoLimpiezaService.class);
        glzS = mock(IGrupoLimpiezaZonaService.class);
        uS = mock(IUsersService.class);
        paS = mock(IParticipacionActividadService.class);
        egS = mock(IEgresoService.class);
        etS = mock(IExcepcionTurnoService.class);
        auto = new AutomatizacionesRedBeca(eS, riS, heS, nS, pdS, rS, msS, tS, glS, glzS, uS, paS, egS, etS);
        ReflectionTestUtils.setField(auto, "diasRecordatorio", 1);
        ReflectionTestUtils.setField(auto, "horasRevision", 24);

        luna = usuaria(1L, "Luna", "2025-01-10");
        sofia = usuaria(2L, "Sofía", "2025-02-10");
        cami = usuaria(3L, "Camila", "2025-03-10");
        g1 = grupo(10L, "Grupo 1");
        g2 = grupo(11L, "Grupo 2");
        g3 = grupo(12L, "Grupo 3");
    }

    // ==================== Rotación mensual de limpieza (HU-020) ====================

    @Test
    @DisplayName("CA-HU020-02: cada beneficiaria avanza al grupo siguiente")
    void rotacionAvanzaAlGrupoSiguiente() {
        prepararLimpieza(List.of(luna, sofia, cami));
        when(tS.listarPorRangoFechas(LocalDate.parse("2027-01-01"), LocalDate.parse("2027-01-31")))
                .thenReturn(List.of(turno(luna, g1), turno(sofia, g2), turno(cami, g3)));

        auto.generarRotacionLimpieza(YearMonth.parse("2027-02"));

        ArgumentCaptor<Turno> captor = ArgumentCaptor.forClass(Turno.class);
        verify(tS, times(3)).insert(captor.capture());
        Map<String, String> asignacion = captor.getAllValues().stream()
                .collect(Collectors.toMap(t -> t.getUser().getApodo(), t -> t.getGrupoLimpieza().getNombre()));
        assertEquals(Map.of("Luna", "Grupo 2", "Sofía", "Grupo 3", "Camila", "Grupo 1"), asignacion);
        assertTrue(captor.getAllValues().stream().allMatch(t -> "AUTOMATICO".equals(t.getOrigen())));
    }

    @Test
    @DisplayName("CA-HU020-04: si el cronograma ya existe, no se duplica")
    void rotacionNoDuplica() {
        prepararLimpieza(List.of(luna, sofia, cami));
        when(tS.listarPorRangoFechas(LocalDate.parse("2027-02-01"), LocalDate.parse("2027-02-28")))
                .thenReturn(List.of(turno(luna, g2)));

        List<String> r = auto.generarRotacionLimpieza(YearMonth.parse("2027-02"));

        verify(tS, never()).insert(any());
        assertTrue(r.get(0).contains("ya existe"));
    }

    @Test
    @DisplayName("CA-HU020-07: sin cronograma anterior no se inventa el orden")
    void rotacionSinMesAnterior() {
        prepararLimpieza(List.of(luna, sofia, cami));

        List<String> r = auto.generarRotacionLimpieza(YearMonth.parse("2027-02"));

        verify(tS, never()).insert(any());
        assertTrue(r.get(0).contains("no hay cronograma"));
    }

    @Test
    @DisplayName("RN-31/RN-39: si no coinciden beneficiarias y grupos, interviene el equipo técnico")
    void rotacionConGruposInsuficientes() {
        prepararLimpieza(List.of(luna, sofia));   // 2 beneficiarias y 3 grupos

        List<String> r = auto.generarRotacionLimpieza(YearMonth.parse("2027-02"));

        verify(tS, never()).insert(any());
        assertTrue(r.get(0).contains("Ajusta la agrupación"));
    }

    // ==================== Turnos semanales (HU-068) ====================

    @Test
    @DisplayName("CA-HU068-02: el turno de basura sigue el orden de diciembre")
    void basuraContinuaConLaSiguiente() {
        participan("BASURA", List.of(luna, sofia, cami));
        when(tS.listarPorRangoFechas(LocalDate.parse("2027-01-04"), LocalDate.parse("2027-01-10"))).thenReturn(List.of());
        // Diciembre: Camila, Luna, Sofía (no es el orden de ingreso) -> en enero le toca otra vez a Camila
        when(tS.list()).thenReturn(List.of(basura(cami, "2026-12-13"), basura(luna, "2026-12-20"), basura(sofia, "2027-01-03")));

        auto.generarRotacionSemanal("BASURA", LocalDate.parse("2027-01-06"));   // un miércoles: se usa su lunes

        ArgumentCaptor<Turno> captor = ArgumentCaptor.forClass(Turno.class);
        verify(tS).insert(captor.capture());
        assertEquals("Camila", captor.getValue().getUser().getApodo());
        assertEquals(LocalDate.parse("2027-01-10"), captor.getValue().getFechaProgramada()); // domingo
    }

    @Test
    @DisplayName("CA-HU068-06/07: no recibe turno quien está deshabilitada o egresada")
    void basuraExcluyeDeshabilitadasYEgresadas() {
        sofia.setEnabled(false);
        cami.setFechaEgreso(LocalDate.parse("2027-01-05"));
        participan("BASURA", List.of(luna, sofia, cami));
        when(tS.listarPorRangoFechas(any(), any())).thenReturn(List.of());
        when(tS.list()).thenReturn(List.of(basura(luna, "2026-12-27"), basura(sofia, "2026-12-13"), basura(cami, "2026-12-20")));

        auto.generarRotacionSemanal("BASURA", LocalDate.parse("2027-01-04"));

        ArgumentCaptor<Turno> captor = ArgumentCaptor.forClass(Turno.class);
        verify(tS).insert(captor.capture());
        assertEquals("Luna", captor.getValue().getUser().getApodo());
    }

    // ==================== Aceptación automática (HU-029) ====================

    @Test
    @DisplayName("CA-HU029-01: vencido el plazo sin observaciones, queda ACEPTADA_AUTOMATICA")
    void aceptaEntregaVencida() {
        EntregaLimpieza e = entrega(1L, "PENDIENTE", LocalDateTime.now().minusDays(3));
        when(eS.list()).thenReturn(List.of(e));
        when(riS.listarNoCumplidosPorEntrega(1L)).thenReturn(List.of());

        auto.aceptarEntregasVencidas();

        assertEquals("ACEPTADA_AUTOMATICA", e.getEstadoRevision());
        assertEquals("AUTOMATICA", e.getTipoAceptacion());
        verify(heS).insert(any());
        verify(nS, times(2)).insert(any());   // CA-HU029-08: se notifica a ambas
    }

    @Test
    @DisplayName("Dentro del plazo no se acepta")
    void noAceptaDentroDelPlazo() {
        EntregaLimpieza e = entrega(1L, "PENDIENTE", LocalDateTime.now());
        when(eS.list()).thenReturn(List.of(e));

        auto.aceptarEntregasVencidas();

        assertEquals("PENDIENTE", e.getEstadoRevision());
        verify(eS, never()).update(any());
    }

    @Test
    @DisplayName("CA-HU029-03/07: rechazadas, aceptadas o con observaciones no cambian")
    void respetaRevisionesYObservaciones() {
        EntregaLimpieza rechazada = entrega(1L, "RECHAZADA", LocalDateTime.now().minusDays(3));
        EntregaLimpieza aceptada = entrega(2L, "ACEPTADA", LocalDateTime.now().minusDays(3));
        EntregaLimpieza conObservacion = entrega(3L, "PENDIENTE", LocalDateTime.now().minusDays(3));
        when(eS.list()).thenReturn(List.of(rechazada, aceptada, conObservacion));
        when(riS.listarNoCumplidosPorEntrega(3L)).thenReturn(List.of(new RevisionItem()));

        List<String> r = auto.aceptarEntregasVencidas();

        assertTrue(r.isEmpty());
        verify(eS, never()).update(any());
    }

    // ==================== Ayudas ====================

    private void prepararLimpieza(List<Users> habilitadas) {
        when(glS.list()).thenReturn(List.of(g1, g2, g3));
        when(glzS.listarPorGrupo(any())).thenReturn(List.of());
        when(tS.listarPorRangoFechas(any(), any())).thenReturn(List.of());
        participan("LIMPIEZA", habilitadas);
    }

    private void participan(String actividad, List<Users> usuarias) {
        List<ParticipacionActividad> ps = new ArrayList<>();
        for (Users u : usuarias) {
            ParticipacionActividad p = new ParticipacionActividad();
            p.setUser(u);
            p.setTipoActividad(actividad);
            p.setActiva(true);
            ps.add(p);
        }
        when(paS.listarActivasPorActividad(actividad)).thenReturn(ps);
        when(uS.list()).thenReturn(List.of(luna, sofia, cami));
    }

    private Users usuaria(Long id, String apodo, String ingreso) {
        Users u = new Users();
        u.setId(id);
        u.setApodo(apodo);
        u.setEnabled(true);
        u.setFechaIngreso(LocalDate.parse(ingreso));
        return u;
    }

    private GrupoLimpieza grupo(Long id, String nombre) {
        GrupoLimpieza g = new GrupoLimpieza();
        g.setIdGrupo(id);
        g.setNombre(nombre);
        g.setFechaInicio(LocalDate.parse("2026-12-01"));
        return g;
    }

    private Turno turno(Users u, GrupoLimpieza g) {
        Turno t = new Turno();
        t.setTipoActividad("LIMPIEZA");
        t.setUser(u);
        t.setGrupoLimpieza(g);
        t.setFechaProgramada(LocalDate.parse("2027-01-31"));
        return t;
    }

    private Turno basura(Users u, String domingo) {
        Turno t = turno(u, null);
        t.setTipoActividad("BASURA");
        t.setFechaProgramada(LocalDate.parse(domingo));
        return t;
    }

    @Test
    @DisplayName("Sin turnos anteriores no se inventa el orden de basura")
    void basuraSinHistorial() {
        participan("BASURA", List.of(luna, sofia, cami));
        when(tS.listarPorRangoFechas(any(), any())).thenReturn(List.of());
        when(tS.list()).thenReturn(List.of());

        List<String> r = auto.generarRotacionSemanal("BASURA", LocalDate.parse("2027-01-04"));

        verify(tS, never()).insert(any());
        assertTrue(r.get(0).contains("no hay turnos anteriores"));
    }

    @Test
    @DisplayName("El menú aprobado se publica 2 días antes de su semana, no antes")
    void publicaMenuDosDiasAntes() {
        ReflectionTestUtils.setField(auto, "diasAntesPublicacion", 2);
        MenuSemanal enDosDias = new MenuSemanal();
        enDosDias.setEstado("APROBADO");
        enDosDias.setFechaInicio(LocalDate.now(AutomatizacionesRedBeca.LIMA).plusDays(2));
        MenuSemanal enTresDias = new MenuSemanal();
        enTresDias.setEstado("APROBADO");
        enTresDias.setFechaInicio(LocalDate.now(AutomatizacionesRedBeca.LIMA).plusDays(3));
        when(msS.listarPorEstado("APROBADO")).thenReturn(List.of(enDosDias, enTresDias));

        auto.publicarMenusAprobados();

        assertEquals("PUBLICADO", enDosDias.getEstado());
        assertEquals("APROBADO", enTresDias.getEstado());
    }

    private EntregaLimpieza entrega(Long id, String estado, LocalDateTime fechaEntrega) {
        EntregaLimpieza e = new EntregaLimpieza();
        e.setIdEntrega(id);
        e.setEstadoRevision(estado);
        e.setFechaEntrega(fechaEntrega);
        e.setTurno(turno(cami, null));
        e.setRevisora(sofia);
        return e;
    }

    // ==================== Correcciones, recordatorios y egresos ====================

    @Test
    @DisplayName("CA-HU028-06: recordatorio a la responsable un día antes de que venza su corrección (sin duplicar)")
    void recordatorioDeCorreccion() {
        EntregaLimpieza e = entrega(luna);
        when(eS.listarCorreccionesPorVencer(any(), any())).thenReturn(List.of(e));
        when(eS.listarCorreccionesVencidas(any())).thenReturn(List.of());
        auto.revisarCorrecciones();
        verify(nS).notificar(eq(luna), eq("RECORDATORIO_CORRECCION"), anyString(), eq(5L));
        when(nS.existeNotificacion(1L, "RECORDATORIO_CORRECCION", 5L)).thenReturn(true);
        auto.revisarCorrecciones();
        verify(nS, times(1)).notificar(eq(luna), eq("RECORDATORIO_CORRECCION"), anyString(), eq(5L));
    }

    @Test
    @DisplayName("CA-HU028-07: corrección vencida, se alerta al equipo técnico")
    void correccionVencidaAvisaAlEquipo() {
        Users rocio = usuaria(9L, "Rocío", "2024-01-01");
        when(eS.listarCorreccionesPorVencer(any(), any())).thenReturn(List.of());
        when(eS.listarCorreccionesVencidas(any())).thenReturn(List.of(entrega(luna)));
        when(uS.buscarPorRolYEstado("ADMIN", true)).thenReturn(List.of(rocio));
        auto.revisarCorrecciones();
        verify(nS).notificar(eq(rocio), eq("CORRECCION_VENCIDA"), anyString(), eq(5L));
    }

    @Test
    @DisplayName("CA-HU072-08 y 06: el recordatorio va a la sustituta aprobada y no a cuentas desactivadas")
    void recordatorioDeTurno() {
        Turno t1 = turno(20L, luna);
        Turno t2 = turno(21L, sofia);
        sofia.setEnabled(false);
        ExcepcionTurno ex = new ExcepcionTurno();
        ex.setSustituta(cami);
        when(tS.listarPendientesEntre(any(), any())).thenReturn(List.of(t1, t2));
        when(etS.listarSustitucionesAprobadas(20L)).thenReturn(List.of(ex));
        when(etS.listarSustitucionesAprobadas(21L)).thenReturn(List.of());
        auto.recordarTurnos();
        verify(nS).notificar(eq(cami), eq("RECORDATORIO"), anyString(), eq(20L));
        verify(nS, never()).notificar(eq(luna), anyString(), anyString(), any());
        verify(nS, never()).notificar(eq(sofia), anyString(), anyString(), any());
    }

    @Test
    @DisplayName("CA-HU095-01 y 02: el egreso confirmado se ejecuta, desactiva la cuenta y avisa al equipo técnico")
    void ejecutaEgreso() {
        Users rocio = usuaria(9L, "Rocío", "2024-01-01");
        Egreso eg = new Egreso();
        eg.setIdEgreso(30L);
        eg.setUsuario(luna);
        eg.setEstado("CONFIRMADO");
        eg.setFechaProgramada(LocalDate.now(AutomatizacionesRedBeca.LIMA));
        when(egS.listarPorEjecutar(any())).thenReturn(List.of(eg));
        when(egS.pendientesDeUsuaria(eq(1L), any())).thenReturn(new ArrayList<>(List.<Object[]>of(new Object[]{"TURNO", 1L, "x", LocalDate.now(), "PENDIENTE"})));
        when(uS.buscarPorRolYEstado("ADMIN", true)).thenReturn(List.of(rocio));
        auto.ejecutarEgresos();
        assertEquals("EJECUTADO", eg.getEstado());
        assertFalse(luna.getEnabled());
        assertNotNull(luna.getFechaEgreso());
        verify(uS).update(luna);
        verify(nS).notificar(eq(rocio), eq("EGRESO"), contains("1 responsabilidades pendientes"), eq(30L));
    }

    private EntregaLimpieza entrega(Users duena) {
        EntregaLimpieza e = new EntregaLimpieza();
        e.setIdEntrega(5L);
        e.setEstadoRevision("RECHAZADA");
        e.setFechaLimiteCorreccion(LocalDateTime.now().plusHours(12));
        e.setTurno(turno(40L, duena));
        return e;
    }

    private Turno turno(Long id, Users u) {
        Turno t = new Turno();
        t.setIdTurno(id);
        t.setUser(u);
        t.setTipoActividad("BASURA");
        t.setEstado("PENDIENTE");
        t.setFechaProgramada(LocalDate.now(AutomatizacionesRedBeca.LIMA).plusDays(1));
        return t;
    }
}
