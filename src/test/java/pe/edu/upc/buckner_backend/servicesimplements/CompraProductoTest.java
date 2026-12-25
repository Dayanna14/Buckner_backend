package pe.edu.upc.buckner_backend.servicesimplements;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.upc.buckner_backend.dtos.CompraProductoDTO;
import pe.edu.upc.buckner_backend.dtos.ProductoReconocidoDTO;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.repositories.ICompraProductoRepository;
import pe.edu.upc.buckner_backend.repositories.INombreProductoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMovimientoInventarioService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// La compra conectada: lista, despensa, precios y memoria de nombres
class CompraProductoTest {
    private final ICompraProductoRepository cpR = mock(ICompraProductoRepository.class);
    private final INombreProductoRepository npR = mock(INombreProductoRepository.class);
    private final IProductoService pS = mock(IProductoService.class);
    private final IMovimientoInventarioService miS = mock(IMovimientoInventarioService.class);
    private final IItemListaCompraService ilcS = mock(IItemListaCompraService.class);
    private final CompraProductoServiceImplement s = new CompraProductoServiceImplement(cpR, npR, pS,
            new DespensaServiceImplement(pS, miS, null, null, null, null, ilcS, null), ilcS);
    private final Map<String, NombreProducto> memoria = new HashMap<>();
    private final Users luna = new Users();
    private Producto avena;
    private Comprobante c;
    private ItemListaCompra item;

    @BeforeEach
    void preparar() {
        avena = new Producto();
        avena.setIdProducto(5L);
        avena.setStockEstimado(new BigDecimal("1"));
        when(pS.listId(5L)).thenReturn(Optional.of(avena));
        when(npR.findByClave(any())).thenAnswer(i -> Optional.ofNullable(memoria.get((String) i.getArgument(0))));
        when(npR.save(any())).thenAnswer(i -> {
            NombreProducto n = i.getArgument(0);
            memoria.put(n.getClave(), n);
            return n;
        });
        ListaCompra l = new ListaCompra();
        l.setIdLista(3L);
        l.setCerrada(false);
        item = new ItemListaCompra();
        item.setProducto(avena);
        item.setEstado("PENDIENTE");
        when(ilcS.listarPorLista(3L)).thenReturn(List.of(item));
        c = new Comprobante();
        c.setIdComprobante(8L);
        c.setSerie("F001");
        c.setNumero("1");
        c.setListaCompra(l);
    }

    private CompraProductoDTO renglon(String texto, Long idProducto, String unidades, String cantidad, String importe) {
        CompraProductoDTO d = new CompraProductoDTO();
        d.setTexto(texto);
        d.setIdProducto(idProducto);
        d.setUnidades(new BigDecimal(unidades));
        d.setCantidad(cantidad == null ? null : new BigDecimal(cantidad));
        d.setImporte(importe == null ? null : new BigDecimal(importe));
        return d;
    }

    @Test
    @DisplayName("Sube la despensa, marca la lista con su precio y aprende el nombre")
    void compra() {
        int n = s.registrar(c, List.of(renglon("AVN X 2KG", 5L, "2", "4", "32.00"), renglon("BOLSA", null, "1", null, "0.20")), luna);
        assertEquals(1, n);
        assertEquals(new BigDecimal("5"), avena.getStockEstimado());
        assertEquals("COMPRADO", item.getEstado());
        assertEquals(new BigDecimal("8.00"), item.getPrecioUnitario());
        List<ProductoReconocidoDTO> r = s.reconocer(List.of(renglon("avn x 2kg", null, "1", null, null), renglon("B0LSA", null, "1", null, null), renglon("OTRO", null, "1", null, null)));
        assertEquals(5L, r.get(0).getIdProducto());
        assertEquals(0, new BigDecimal("2").compareTo(r.get(0).getContenido()));
        assertTrue(r.get(1).getConocido());
        assertNull(r.get(1).getIdProducto());
        assertFalse(r.get(2).getConocido());
    }

    @Test
    @DisplayName("El mismo producto en dos renglones se suma una vez en la despensa")
    void dosRenglones() {
        s.registrar(c, List.of(renglon("A", 5L, "1", "1", "5.00"), renglon("B", 5L, "1", "2", "7.00")), luna);
        assertEquals(new BigDecimal("4"), avena.getStockEstimado());
        assertEquals(new BigDecimal("4.00"), item.getPrecioUnitario());
        verify(miS, times(1)).insert(any());
    }

    @Test
    @DisplayName("Sin precio (mercado) igual sube la despensa y marca la lista")
    void sinPrecio() {
        s.registrar(c, List.of(renglon(null, 5L, "1", "3", null)), luna);
        assertEquals(new BigDecimal("4"), avena.getStockEstimado());
        assertNull(item.getPrecioUnitario());
        assertTrue(memoria.isEmpty());
        assertThrows(BusinessException.class, () -> s.registrar(c, List.of(renglon("X", 5L, "1", null, null)), luna));
    }

    @Test
    @DisplayName("Al anular baja lo que subió, sin dejar la despensa en negativo")
    void anular() {
        CompraProducto cp = new CompraProducto();
        cp.setProducto(avena);
        cp.setCantidad(new BigDecimal("4"));
        avena.setStockEstimado(new BigDecimal("1.5"));
        item.setEstado("COMPRADO");
        when(cpR.findByComprobante_IdComprobante(8L)).thenReturn(List.of(cp));
        s.revertir(c, luna);
        assertEquals(0, avena.getStockEstimado().signum());
        assertEquals("PENDIENTE", item.getEstado());
        verify(cpR).deleteAll(List.of(cp));
    }

    @Test
    @DisplayName("Lo que las chicas pidieron de aseo se marca mientras alcance y no se queda en la despensa")
    void listasDeAseo() {
        Producto shampoo = new Producto();
        shampoo.setIdProducto(6L);
        shampoo.setCategoria("Aseo personal");
        shampoo.setNombre("Shampoo");
        shampoo.setStockEstimado(BigDecimal.ONE);
        when(pS.listId(6L)).thenReturn(Optional.of(shampoo));
        List<ItemListaCompra> pedidos = java.util.stream.Stream.of("1", "2", "1").map(q -> {
            ItemListaCompra i = new ItemListaCompra();
            i.setProducto(shampoo);
            i.setCantidad(new BigDecimal(q));
            i.setEstado("PENDIENTE");
            return i;
        }).toList();
        when(ilcS.pendientesPersonales(6L)).thenReturn(pedidos);
        s.registrar(c, List.of(renglon("SHAMPOO", 6L, "3", "3", "30.00")), luna);
        assertEquals(List.of("COMPRADO", "COMPRADO", "PENDIENTE"), pedidos.stream().map(ItemListaCompra::getEstado).toList());
        assertEquals(new BigDecimal("10.00"), pedidos.get(0).getPrecioUnitario());
        assertEquals(BigDecimal.ONE, shampoo.getStockEstimado()); // entraron 3 y se repartieron 3
    }
}
