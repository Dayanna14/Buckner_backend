package pe.edu.upc.buckner_backend.servicesimplements;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import pe.edu.upc.buckner_backend.dtos.GastoRegistradoDTO;
import pe.edu.upc.buckner_backend.dtos.RegistroGastoDTO;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// La foto crea el gasto: comprobante, gasto y turno de compras en un solo paso
class RegistroGastoTest {
    private final IComprobanteService cS = mock(IComprobanteService.class);
    private final IGastoService gS = mock(IGastoService.class);
    private final ICategoriaGastoService cgS = mock(ICategoriaGastoService.class);
    private final IProveedorService pS = mock(IProveedorService.class);
    private final IPeriodoEconomicoService peS = mock(IPeriodoEconomicoService.class);
    private final IReporteMensualService rmS = mock(IReporteMensualService.class);
    private final IListaCompraService lcS = mock(IListaCompraService.class);
    private final ITurnoService tS = mock(ITurnoService.class);
    private final IExcepcionTurnoService etS = mock(IExcepcionTurnoService.class);
    private final RegistroGastoServiceImplement s = new RegistroGastoServiceImplement(cS, gS, cgS, pS, peS, rmS, lcS, tS, etS, mock(ICompraProductoService.class));
    private final LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
    private Users luna, sofia;

    @BeforeEach
    void preparar() {
        ReflectionTestUtils.setField(s, "rucResidencia", "20513860511");
        luna = new Users();
        luna.setId(1L);
        sofia = new Users();
        sofia.setId(2L);
        CategoriaGasto g = new CategoriaGasto();
        g.setIdCategoria(1L);
        g.setNombre("Alimentación");
        g.setCodigo("0302");
        g.setActiva(true);
        when(cgS.listId(1L)).thenReturn(Optional.of(g));
        when(peS.buscarPorMes(any())).thenReturn(Optional.empty());
        Proveedor p = new Proveedor();
        p.setIdProveedor(7L);
        when(pS.obtenerOCrear(any(), any())).thenReturn(p);
        ListaCompra l = new ListaCompra();
        l.setTipo("SEMANAL");
        when(lcS.listId(5L)).thenReturn(Optional.of(l));
    }

    private RegistroGastoDTO factura() {
        RegistroGastoDTO d = new RegistroGastoDTO();
        d.setTipo("F");
        d.setSerie("f001");
        d.setNumero("1234");
        d.setFecha(hoy);
        d.setTotal(new BigDecimal("52.30"));
        d.setRucEmisor("20608300393");
        d.setRucCliente("20513860511");
        d.setIdCategoria(1L);
        d.setDetalle(" Arroz ");
        d.setFotoUrl("https://foto");
        return d;
    }

    private Turno turno(Users u) {
        Turno t = new Turno();
        t.setIdTurno(9L);
        t.setTipoActividad("COMPRAS");
        t.setEstado("PENDIENTE");
        t.setUser(u);
        when(tS.listarPendientesEntre(any(), any())).thenReturn(List.of(t));
        return t;
    }

    @Test
    @DisplayName("Una factura crea su comprobante y su gasto, sin esperar otra aprobación")
    void factura_ok() {
        GastoRegistradoDTO r = s.registrar(factura(), luna);
        assertEquals("0302", r.getCodigo());
        assertTrue(r.getFacturaCorrecta());
        assertFalse(r.getTurnoCerrado());
        ArgumentCaptor<Comprobante> c = ArgumentCaptor.forClass(Comprobante.class);
        ArgumentCaptor<Gasto> g = ArgumentCaptor.forClass(Gasto.class);
        verify(cS).insert(c.capture());
        verify(gS).insert(g.capture());
        assertEquals("F001", c.getValue().getSerie());
        assertSame(luna, c.getValue().getConfirmadoPor());
        assertSame(c.getValue(), g.getValue().getComprobante());
        assertEquals("Arroz", g.getValue().getConcepto());
        assertEquals(new BigDecimal("52.30"), g.getValue().getMonto());
    }

    @Test
    @DisplayName("Avisa si la factura no está a nombre de Buckner, pero la guarda")
    void otroNombre() {
        RegistroGastoDTO d = factura();
        d.setRucCliente(null);
        assertFalse(s.registrar(d, luna).getFacturaCorrecta());
        d.setTipo("B");
        assertTrue(s.registrar(d, luna).getFacturaCorrecta(), "Una boleta no lleva el RUC de Buckner");
    }

    @Test
    @DisplayName("Repetida, con fecha futura o de un mes cerrado: no guarda nada")
    void rechazos() {
        when(cS.existeDocumento(eq(7L), eq("F"), eq("F001"), eq("1234"), isNull())).thenReturn(true);
        assertThrows(BusinessException.class, () -> s.registrar(factura(), luna));
        RegistroGastoDTO futura = factura();
        futura.setFecha(hoy.plusDays(1));
        assertThrows(BusinessException.class, () -> s.registrar(futura, luna));
        when(rmS.mesAprobado(any())).thenReturn(true);
        assertThrows(BusinessException.class, () -> s.registrar(factura(), luna));
        verify(cS, never()).insert(any());
        verify(gS, never()).insert(any());
    }

    @Test
    @DisplayName("El recibo de Buckner no necesita tienda ni serie")
    void recibo() {
        RegistroGastoDTO d = factura();
        d.setTipo("R");
        d.setSerie(null);
        d.setNumero("005113");
        d.setRucEmisor(null);
        d.setRazonSocial("Señora de las verduras");
        s.registrar(d, luna);
        ArgumentCaptor<Comprobante> c = ArgumentCaptor.forClass(Comprobante.class);
        verify(cS).insert(c.capture());
        assertEquals("R", c.getValue().getSerie());
        assertEquals("Señora de las verduras", c.getValue().getEmisorNombre());
        d.setNumero("51A");
        assertThrows(BusinessException.class, () -> s.registrar(d, luna));
    }

    @Test
    @DisplayName("La compra de la semana cierra el turno de quien compró, no el de otra")
    void turno() {
        RegistroGastoDTO d = factura();
        d.setIdLista(5L);
        Turno ajeno = turno(sofia);
        assertFalse(s.registrar(d, luna).getTurnoCerrado());
        assertEquals("PENDIENTE", ajeno.getEstado());
        Turno mio = turno(luna);
        assertTrue(s.registrar(d, luna).getTurnoCerrado());
        assertEquals("CUMPLIDO", mio.getEstado());
        // Si otra la reemplaza, el turno es de la reemplazante
        Turno cedido = turno(luna);
        ExcepcionTurno e = new ExcepcionTurno();
        e.setSustituta(sofia);
        when(etS.listarSustitucionesAprobadas(9L)).thenReturn(List.of(e));
        assertFalse(s.registrar(d, luna).getTurnoCerrado());
        assertEquals("PENDIENTE", cedido.getEstado());
    }
}
