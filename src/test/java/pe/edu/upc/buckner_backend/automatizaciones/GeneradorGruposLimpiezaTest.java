package pe.edu.upc.buckner_backend.automatizaciones;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.entities.GrupoLimpiezaZona;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// Pruebas de la agrupación automática de zonas (HU-022 y HU-023) con el ejemplo del documento (9.5.1 y 9.5.2)
class GeneradorGruposLimpiezaTest {

    private IZonaService zS;
    private ICompatibilidadZonaService czS;
    private IGrupoLimpiezaService glS;
    private IGrupoLimpiezaZonaService glzS;
    private IUsersService uS;
    private GeneradorGruposLimpieza generador;
    private List<Zona> zonas;
    private final YearMonth mes = YearMonth.of(2027, 1);

    @BeforeEach
    void preparar() {
        zS = mock(IZonaService.class);
        czS = mock(ICompatibilidadZonaService.class);
        glS = mock(IGrupoLimpiezaService.class);
        glzS = mock(IGrupoLimpiezaZonaService.class);
        uS = mock(IUsersService.class);
        generador = new GeneradorGruposLimpieza(zS, czS, glS, glzS, uS, mock(INotificacionService.class));
        // Esfuerzos de ejemplo del documento
        zonas = List.of(zona(1L, "Cocina", 5), zona(2L, "Lavandería", 3), zona(3L, "Escalera y baño", 4),
                zona(4L, "Oficina", 2), zona(5L, "Sala y comedor", 4), zona(6L, "Ventanas", 2), zona(7L, "Patio interno y externo", 4));
        when(zS.listarActivas()).thenReturn(zonas);
        when(glS.vigentesEn(any())).thenReturn(new ArrayList<>());
    }

    @Test
    @DisplayName("CA-HU022-01 y 03: con 6 beneficiarias se juntan Oficina y Ventanas (menor esfuerzo) y Cocina queda sola")
    void seisBeneficiarias() {
        when(uS.contarHabilitadas(eq("LIMPIEZA"), any())).thenReturn(6);
        List<GrupoLimpieza> grupos = generador.generar(mes, false);
        assertEquals(6, grupos.size());
        assertTrue(grupos.stream().anyMatch(g -> g.getNombre().endsWith("Oficina + Ventanas") && g.getEsfuerzoTotal() == 4.0));
        assertTrue(grupos.stream().anyMatch(g -> g.getNombre().endsWith(". Cocina")));
        verify(glS, never()).insert(any());
    }

    @Test
    @DisplayName("RN-32: Cocina nunca se agrupa, aunque esté marcada como agrupable y sea la que queda")
    void cocinaNuncaSeAgrupa() {
        when(uS.contarHabilitadas(eq("LIMPIEZA"), any())).thenReturn(2);
        List<GrupoLimpieza> grupos = generador.generar(mes, false);
        assertEquals(2, grupos.size());
        assertTrue(grupos.stream().anyMatch(g -> g.getNombre().equals("Grupo 1. Cocina") || g.getNombre().endsWith(". Cocina")));
    }

    @Test
    @DisplayName("CA-HU022-05: si Oficina y Ventanas son incompatibles, se elige otra pareja")
    void respetaIncompatibles() {
        when(uS.contarHabilitadas(eq("LIMPIEZA"), any())).thenReturn(6);
        when(czS.sonIncompatibles(4L, 6L)).thenReturn(true);
        List<GrupoLimpieza> grupos = generador.generar(mes, false);
        assertFalse(grupos.stream().anyMatch(g -> g.getNombre().contains("Oficina") && g.getNombre().contains("Ventanas")));
        assertEquals(6, grupos.size());
    }

    @Test
    @DisplayName("CA-HU022-08: si no hay agrupación válida, no se publica nada")
    void sinAgrupacionValida() {
        when(uS.contarHabilitadas(eq("LIMPIEZA"), any())).thenReturn(1);
        assertThrows(BusinessException.class, () -> generador.generar(mes, true));
        verify(glS, never()).insert(any());
    }

    @Test
    @DisplayName("CA-HU023-05: si la configuración no cambia, se mantienen los grupos vigentes")
    void mantieneConfiguracionVigente() {
        when(uS.contarHabilitadas(eq("LIMPIEZA"), any())).thenReturn(7);
        List<GrupoLimpieza> vigentes = new ArrayList<>();
        for (Zona z : zonas) {
            GrupoLimpieza g = new GrupoLimpieza();
            g.setIdGrupo(z.getIdZona() + 100);
            g.setNombre(z.getNombre());
            g.setFechaInicio(LocalDate.of(2026, 12, 1));
            vigentes.add(g);
            GrupoLimpiezaZona gz = new GrupoLimpiezaZona();
            gz.setGrupo(g);
            gz.setZona(z);
            when(glzS.listarPorGrupo(g.getIdGrupo())).thenReturn(List.of(gz));
        }
        when(glS.vigentesEn(any())).thenReturn(vigentes);
        assertSame(vigentes, generador.generar(mes, true));
        verify(glS, never()).insert(any());
        verify(glS, never()).update(any());
    }

    @Test
    @DisplayName("HU-023 y RN-37: al confirmar, los grupos anteriores se cierran (no se borran) y se registran los nuevos")
    void confirmarCierraYRegistra() {
        when(uS.contarHabilitadas(eq("LIMPIEZA"), any())).thenReturn(6);
        GrupoLimpieza anterior = new GrupoLimpieza();
        anterior.setIdGrupo(50L);
        anterior.setFechaInicio(LocalDate.of(2026, 12, 1));
        when(glS.vigentesEn(any())).thenReturn(List.of(anterior));
        generador.generar(mes, true);
        assertEquals(LocalDate.of(2026, 12, 31), anterior.getFechaFin());
        verify(glS, times(6)).insert(any());
        verify(glzS, times(7)).insert(any());
        verify(glS, never()).delete(any());
    }

    @Test
    @DisplayName("Más beneficiarias que zonas: lo resuelve el equipo técnico")
    void masBeneficiariasQueZonas() {
        when(uS.contarHabilitadas(eq("LIMPIEZA"), any())).thenReturn(8);
        assertThrows(BusinessException.class, () -> generador.generar(mes, false));
    }

    private Zona zona(Long id, String nombre, double esfuerzo) {
        Zona z = new Zona();
        z.setIdZona(id);
        z.setNombre(nombre);
        z.setActiva(true);
        z.setAgrupable(true);
        z.setEsfuerzoEstimado(esfuerzo);
        return z;
    }
}
