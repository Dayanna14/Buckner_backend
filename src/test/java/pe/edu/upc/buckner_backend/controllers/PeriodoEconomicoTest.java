package pe.edu.upc.buckner_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import pe.edu.upc.buckner_backend.dtos.PeriodoEconomicoDTO;
import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoEconomicoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// El saldo del mes: recibido - gastos - comisión, y su devolución
class PeriodoEconomicoTest {
    private final IPeriodoEconomicoService peS = mock(IPeriodoEconomicoService.class);
    private final IReporteMensualService rmS = mock(IReporteMensualService.class);
    private final PeriodoEconomicoController c = new PeriodoEconomicoController(peS, rmS, new ModelMapper());

    @BeforeEach
    void preparar() {
        when(peS.buscarPorMes(any())).thenReturn(Optional.empty());
        when(peS.gastadoPorGrupo(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))).thenReturn(List.of(
                new Object[]{1L, "Alimentación", "0302", new BigDecimal("2656.75"), 7L},
                new Object[]{6L, "Mantenimiento", "0303", new BigDecimal("411.70"), 4L}));
    }

    private PeriodoEconomicoDTO dinero(String recibido, String comision, String devuelto) {
        PeriodoEconomicoDTO dto = new PeriodoEconomicoDTO();
        dto.setMes("2026-12");
        dto.setMontoRecibido(new BigDecimal(recibido));
        dto.setComisionBancaria(new BigDecimal(comision));
        if (devuelto != null) {
            dto.setMontoDevuelto(new BigDecimal(devuelto));
            dto.setFechaDevolucion(LocalDate.of(2026, 12, 31));
        }
        return dto;
    }

    @Test
    @DisplayName("Un mes sin nada anotado se ve en cero y no se guarda")
    void mesVacio() {
        PeriodoEconomicoDTO r = c.buscarMes("2026-12").getBody();
        assertEquals("ABIERTO", r.getEstado());
        assertEquals(new BigDecimal("3068.45"), r.getGastado());
        assertEquals(new BigDecimal("-3068.45"), r.getSaldo());
        assertEquals(0, r.getPorDevolver().signum());
        verify(peS, never()).insert(any());
    }

    @Test
    @DisplayName("El saldo resta los gastos y la comisión")
    void saldo() {
        PeriodoEconomicoDTO r = c.guardar(dinero("3500", "4.51", null)).getBody();
        assertEquals(new BigDecimal("427.04"), r.getSaldo());
        assertEquals(new BigDecimal("427.04"), r.getPorDevolver());
        assertEquals(11L, r.getCantidadGastos());
        verify(peS).insert(any());
    }

    @Test
    @DisplayName("Al anotar la devolución ya no queda nada por devolver")
    void devolucion() {
        PeriodoEconomicoDTO r = c.guardar(dinero("3500", "4.51", "427.04")).getBody();
        assertEquals(0, r.getPorDevolver().signum());
    }

    @Test
    @DisplayName("No se devuelve más de lo que queda, ni sin fecha")
    void devolucionInvalida() {
        assertThrows(BusinessException.class, () -> c.guardar(dinero("3500", "4.51", "500")));
        PeriodoEconomicoDTO sinFecha = dinero("3500", "4.51", "100");
        sinFecha.setFechaDevolucion(null);
        assertThrows(BusinessException.class, () -> c.guardar(sinFecha));
        verify(peS, never()).insert(any());
    }

    @Test
    @DisplayName("Un mes cerrado o con su reporte aprobado no se cambia")
    void cerrado() {
        PeriodoEconomico p = new PeriodoEconomico();
        p.setMes("2026-12");
        p.setEstado("CERRADO");
        when(peS.buscarPorMes("2026-12")).thenReturn(Optional.of(p));
        assertThrows(BusinessException.class, () -> c.guardar(dinero("3500", "0", null)));
        p.setEstado("ABIERTO");
        when(rmS.mesAprobado("2026-12")).thenReturn(true);
        assertThrows(BusinessException.class, () -> c.guardar(dinero("3500", "0", null)));
        verify(peS, never()).update(any());
    }
}
