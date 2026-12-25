package pe.edu.upc.buckner_backend.servicesimplements;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pe.edu.upc.buckner_backend.automatizaciones.GeneradorListaCompra;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// La despensa que se mueve sola: cocinar, «se acabó» y el menú aprobado
class DespensaTest {
    private final IProductoService pS = mock(IProductoService.class);
    private final IMovimientoInventarioService miS = mock(IMovimientoInventarioService.class);
    private final IPlatoMenuService pmS = mock(IPlatoMenuService.class);
    private final IIngredientePlatoService ipS = mock(IIngredientePlatoService.class);
    private final IUsersService uS = mock(IUsersService.class);
    private final IListaCompraService lcS = mock(IListaCompraService.class);
    private final IItemListaCompraService ilcS = mock(IItemListaCompraService.class);
    private final ITurnoService tS = mock(ITurnoService.class);
    private final IMenuSemanalService msS = mock(IMenuSemanalService.class);
    private final INotificacionService nS = mock(INotificacionService.class);
    private final DespensaServiceImplement s = new DespensaServiceImplement(pS, miS, pmS, ipS, uS, lcS, ilcS, tS);
    private final GeneradorListaCompra g = new GeneradorListaCompra(msS, pmS, ipS, lcS, ilcS, pS, tS, uS, nS);
    private final LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
    private final LocalDate domingo = hoy.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY));
    private final Users luna = new Users();
    private Producto lentejas, arroz;
    private MenuSemanal menu;

    private Producto producto(Long id, String stock) {
        Producto p = new Producto();
        p.setIdProducto(id);
        p.setUnidad("kg");
        p.setStockEstimado(new BigDecimal(stock));
        when(pS.listId(id)).thenReturn(Optional.of(p));
        return p;
    }

    private IngredientePlato ingrediente(Producto p, String porPersona) {
        IngredientePlato i = new IngredientePlato();
        i.setProducto(p);
        i.setCantidadPorPersona(new BigDecimal(porPersona));
        return i;
    }

    @BeforeEach
    void preparar() {
        luna.setId(1L);
        lentejas = producto(1L, "1");
        arroz = producto(2L, "0.3");
        menu = new MenuSemanal();
        menu.setIdMenuSemanal(4L);
        menu.setEstado("PUBLICADO");
        menu.setFechaInicio(LocalDate.of(2027, 1, 4));
        Plato pl = new Plato();
        pl.setNombre("Lentejas con arroz");
        VersionReceta v = new VersionReceta();
        v.setIdVersion(6L);
        v.setPlato(pl);
        PlatoMenu pm = new PlatoMenu();
        pm.setMenu(menu);
        pm.setVersionReceta(v);
        when(pmS.listarPorRangoFechas(any(), any())).thenReturn(List.of(pm));
        when(pmS.listarPorMenu(4L)).thenReturn(List.of(pm));
        when(msS.listId(4L)).thenReturn(Optional.of(menu));
        when(ipS.listarPorVersion(6L)).thenReturn(List.of(ingrediente(lentejas, "0.08"), ingrediente(arroz, "0.1")));
        when(uS.listarBeneficiariasActivas()).thenReturn(List.of(luna, luna, luna, luna, luna));
    }

    @Test
    @DisplayName("Cocinar descuenta para todas y nunca deja la despensa en negativo")
    void cocinar() {
        assertEquals(List.of("Lentejas con arroz"), s.descontarCocina(hoy, luna));
        assertEquals(0, new BigDecimal("0.6").compareTo(lentejas.getStockEstimado()));
        assertEquals(0, arroz.getStockEstimado().signum()); // pedía 0.5 y había 0.3
    }

    @Test
    @DisplayName("Si cocinaron dos, se descuenta una sola vez; un menú en borrador no descuenta")
    void cocinarUnaVez() {
        when(miS.existeConNota("Cocina del " + hoy)).thenReturn(true);
        assertTrue(s.descontarCocina(hoy, luna).isEmpty());
        when(miS.existeConNota(any())).thenReturn(false);
        menu.setEstado("BORRADOR");
        assertTrue(s.descontarCocina(hoy, luna).isEmpty());
        verify(miS, never()).insert(any());
    }

    @Test
    @DisplayName("«Se acabó» deja el producto en cero y lo pone en la próxima lista, una sola vez")
    void seAcabo() {
        ListaCompra l = new ListaCompra();
        l.setIdLista(9L);
        l.setTipo("SEMANAL");
        l.setCerrada(false);
        l.setFecha(domingo);
        ListaCompra vieja = new ListaCompra();
        vieja.setIdLista(8L);
        vieja.setTipo("SEMANAL");
        vieja.setFecha(hoy.minusDays(5));
        ListaCompra lejana = new ListaCompra();
        lejana.setIdLista(10L);
        lejana.setTipo("SEMANAL");
        lejana.setCerrada(false);
        lejana.setFecha(domingo.plusDays(7));
        when(lcS.list()).thenReturn(List.of(vieja, lejana, l));
        ItemListaCompra antes = new ItemListaCompra();
        antes.setProducto(arroz);
        antes.setListaCompra(vieja);
        antes.setCantidad(new BigDecimal("5"));
        when(ilcS.list()).thenReturn(List.of(antes));
        s.seAcabo(arroz, luna);
        assertEquals(0, arroz.getStockEstimado().signum());
        ArgumentCaptor<ItemListaCompra> i = ArgumentCaptor.forClass(ItemListaCompra.class);
        verify(ilcS).insert(i.capture());
        assertSame(l, i.getValue().getListaCompra());
        assertEquals(new BigDecimal("5"), i.getValue().getCantidad()); // lo mismo que la última vez
        when(ilcS.listarPorLista(9L)).thenReturn(List.of(i.getValue()));
        s.seAcabo(arroz, luna);
        verify(ilcS, times(1)).insert(any());
        verify(lcS, never()).insert(any());
    }

    @Test
    @DisplayName("Sin lista abierta crea la del domingo")
    void seAcaboSinLista() {
        s.seAcabo(arroz, luna);
        ArgumentCaptor<ListaCompra> l = ArgumentCaptor.forClass(ListaCompra.class);
        verify(lcS).insert(l.capture());
        assertEquals(7, l.getValue().getFecha().getDayOfWeek().getValue());
        assertFalse(l.getValue().getFecha().isBefore(hoy));
    }

    @Test
    @DisplayName("Si la compra de este domingo ya se cerró, va a la del siguiente")
    void seAcaboConListaCerrada() {
        ListaCompra cerrada = new ListaCompra();
        cerrada.setIdLista(7L);
        cerrada.setTipo("SEMANAL");
        cerrada.setCerrada(true);
        cerrada.setFecha(domingo);
        when(lcS.list()).thenReturn(List.of(cerrada));
        s.seAcabo(arroz, luna);
        ArgumentCaptor<ListaCompra> l = ArgumentCaptor.forClass(ListaCompra.class);
        verify(lcS).insert(l.capture());
        assertEquals(domingo.plusDays(7), l.getValue().getFecha());
    }

    @Test
    @DisplayName("El menú aprobado completa la lista que ya existía, sin bajar cantidades ni repetir")
    void menuAprobado() {
        ListaCompra l = new ListaCompra();
        l.setIdLista(9L);
        l.setTipo("SEMANAL");
        l.setCerrada(false);
        l.setFecha(LocalDate.of(2027, 1, 3));
        when(lcS.list()).thenReturn(List.of(l));
        ItemListaCompra ya = new ItemListaCompra();
        ya.setProducto(arroz);
        ya.setCantidad(new BigDecimal("5"));
        ya.setEstado("PENDIENTE");
        when(ilcS.listarPorLista(9L)).thenReturn(List.of(ya));
        when(lcS.calcularCompra(4L, 5)).thenReturn(List.of(
                new Object[]{1L, "Lentejas", "kg", new BigDecimal("2"), BigDecimal.ONE, new BigDecimal("1"), true},
                new Object[]{2L, "Arroz", "kg", new BigDecimal("3"), BigDecimal.ZERO, new BigDecimal("3"), true}));
        assertSame(l, g.alAprobar(4L, luna));
        verify(ilcS, times(1)).insert(any());
        verify(ilcS, never()).update(any());
        verify(lcS, never()).insert(any());
        assertEquals(new BigDecimal("5"), ya.getCantidad());
    }
}
