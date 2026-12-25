package pe.edu.upc.buckner_backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;
import pe.edu.upc.buckner_backend.dtos.PeriodoEconomicoDTO;
import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoEconomicoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import pe.edu.upc.buckner_backend.entities.CategoriaGasto;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.entities.Gasto;
import pe.edu.upc.buckner_backend.entities.ReciboAnulado;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.repositories.IPeriodoEconomicoRepository;
import pe.edu.upc.buckner_backend.repositories.IReciboAnuladoRepository;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesimplements.InformeMesServiceImplement;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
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
    private final IPeriodoEconomicoRepository peR = mock(IPeriodoEconomicoRepository.class);
    private final IReciboAnuladoRepository raR = mock(IReciboAnuladoRepository.class);
    private final IComprobanteService cS = mock(IComprobanteService.class);
    private final InformeMesServiceImplement imS = new InformeMesServiceImplement(peR, raR, cS, new ModelMapper());
    private final PeriodoEconomicoController c = new PeriodoEconomicoController(peS, rmS, imS, mock(UsuariaActual.class));

    @BeforeEach
    void preparar() {
        when(peS.buscarPorMes(any())).thenReturn(Optional.empty());
        ReflectionTestUtils.setField(imS, "rucResidencia", "20513860511");
        when(peR.gastadoPorGrupo(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))).thenReturn(List.of(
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

    private Gasto gasto(String tipo, String rucCliente, Boolean observada) {
        Users u = new Users();
        u.setApodo("Luna");
        CategoriaGasto k = new CategoriaGasto();
        k.setIdCategoria(1L);
        Gasto g = new Gasto();
        g.setIdGasto(1L);
        g.setFecha(LocalDate.of(2026, 12, 5));
        g.setConcepto("Compra");
        g.setMonto(new BigDecimal("42.00"));
        g.setCategoria(k);
        g.setRegistradoPor(u);
        if (tipo != null) {
            Comprobante x = new Comprobante();
            x.setIdComprobante(3L);
            x.setTipo(tipo);
            x.setRucCliente(rucCliente);
            x.setFotoObservada(observada);
            x.setUsuario(u);
            g.setComprobante(x);
        }
        return g;
    }

    private List<String> avisos(Gasto... gastos) {
        when(peR.gastosDelInforme(any(), any())).thenReturn(List.of(gastos));
        return imS.armar("2026-12").getAvisos().stream().map(a -> a.getTipo()).toList();
    }

    @Test
    @DisplayName("Avisa de facturas con otro nombre, fotos pedidas y gastos sin comprobante; lo demás no molesta")
    void avisosDelMes() {
        assertEquals(List.of(), avisos(gasto("F", "20513860511", null), gasto("B", null, false)));
        assertEquals(List.of("OTRO_NOMBRE", "FOTO_PEDIDA"), avisos(gasto("F", null, true)));
        assertEquals(List.of("SIN_COMPROBANTE"), avisos(gasto(null, null, null)));
        Gasto revisada = gasto("F", null, null);
        revisada.getComprobante().setNombreRevisado(true);
        assertEquals(List.of(), avisos(revisada));
    }

    @Test
    @DisplayName("Detecta el recibo que falta en su mes, no los de otro talonario ni los anulados")
    void recibosFaltantes() {
        LocalDate dic = LocalDate.of(2026, 12, 3), nov = LocalDate.of(2026, 11, 20);
        when(cS.recibosRegistrados()).thenReturn(List.of(new Object[]{5108L, nov}, new Object[]{5110L, nov}, new Object[]{5111L, dic},
                new Object[]{5114L, dic}, new Object[]{9001L, dic}));
        when(peR.gastosDelInforme(any(), any())).thenReturn(List.of());
        assertEquals(List.of(5112L, 5113L), imS.armar("2026-12").getAvisos().stream().map(a -> a.getNumero()).toList());
        assertEquals(List.of(5109L), imS.armar("2026-11").getAvisos().stream().map(a -> a.getNumero()).toList());
        ReciboAnulado r = new ReciboAnulado();
        r.setNumero(5112L);
        when(raR.findAll()).thenReturn(List.of(r));
        assertEquals("Falta el recibo 005113", imS.armar("2026-12").getAvisos().get(0).getTitulo());
        assertThrows(BusinessException.class, () -> imS.anularRecibo(5111L, new Users()));
    }

    @Test
    @DisplayName("Para cerrar hace falta el dinero del mes y mirar los avisos")
    void cerrarMes() {
        when(peR.gastosDelInforme(any(), any())).thenReturn(List.of(gasto(null, null, null)));
        when(peR.findByMes("2026-11")).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> imS.cerrar("2026-11", true, new Users()));
        PeriodoEconomico p = new PeriodoEconomico();
        p.setMes("2026-11");
        p.setMontoRecibido(new BigDecimal("3500"));
        when(peR.findByMes("2026-11")).thenReturn(Optional.of(p));
        assertThrows(BusinessException.class, () -> imS.cerrar("2026-11", false, new Users()));
        assertEquals("ABIERTO", p.getEstado());
        assertEquals("CERRADO", imS.cerrar("2026-11", true, new Users()).getPeriodo().getEstado());
        assertEquals("ABIERTO", imS.reabrir("2026-11").getPeriodo().getEstado());
    }
}
