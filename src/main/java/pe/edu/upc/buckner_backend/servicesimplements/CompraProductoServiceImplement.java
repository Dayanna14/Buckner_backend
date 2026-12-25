package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.ZoneId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.dtos.CompraProductoDTO;
import pe.edu.upc.buckner_backend.dtos.PrecioProductoDTO;
import pe.edu.upc.buckner_backend.dtos.ProductoReconocidoDTO;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.ICompraProductoRepository;
import pe.edu.upc.buckner_backend.repositories.INombreProductoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICompraProductoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IDespensaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;

// La compra conectada: comprobante → lista → despensa → precios
@Service
public class CompraProductoServiceImplement implements ICompraProductoService {
    private final ICompraProductoRepository cpR;
    private final INombreProductoRepository npR;
    private final IProductoService pS;
    private final IDespensaService dS;
    private final IItemListaCompraService ilcS;

    public CompraProductoServiceImplement(ICompraProductoRepository cpR, INombreProductoRepository npR, IProductoService pS,
                                          IDespensaService dS, IItemListaCompraService ilcS) {
        this.cpR = cpR;
        this.npR = npR;
        this.pS = pS;
        this.dS = dS;
        this.ilcS = ilcS;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoReconocidoDTO> reconocer(List<CompraProductoDTO> renglones) {
        Map<String, Producto> porCodigo = new HashMap<>();
        for (Producto p : pS.list()) {
            if (p.getCodigoBarras() != null && !p.getCodigoBarras().isBlank() && !Boolean.FALSE.equals(p.getActivo())) {
                porCodigo.put(p.getCodigoBarras().trim(), p);
            }
        }
        return renglones.stream().map(r -> {
            ProductoReconocidoDTO x = new ProductoReconocidoDTO();
            // Manda lo que ya se confirmó una vez; después, el código de barras del catálogo
            Optional<NombreProducto> n = claves(r).stream().map(npR::findByClave).flatMap(Optional::stream).findFirst()
                    .filter(y -> y.getProducto() == null || !Boolean.FALSE.equals(y.getProducto().getActivo()));
            Producto p = n.isPresent() ? n.get().getProducto() : r.getCodigo() == null ? null : porCodigo.get(r.getCodigo());
            x.setConocido(n.isPresent() || p != null);
            x.setIdProducto(p == null ? null : p.getIdProducto());
            x.setContenido(n.map(NombreProducto::getContenido).orElse(null));
            return x;
        }).toList();
    }

    @Override
    @Transactional
    public int registrar(Comprobante comprobante, List<CompraProductoDTO> renglones, Users quien) {
        Map<Long, BigDecimal[]> porProducto = new LinkedHashMap<>(); // cantidad e importe
        Map<Long, Producto> productos = new HashMap<>();
        Map<Long, CompraProducto> guardados = new HashMap<>();
        for (CompraProductoDTO r : renglones) {
            Producto p = null;
            if (r.getIdProducto() != null) {
                if (r.getCantidad() == null) {
                    throw new BusinessException("Falta la cantidad de un producto.");
                }
                p = productos.computeIfAbsent(r.getIdProducto(), id -> pS.listId(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Uno de los productos ya no existe.")));
                CompraProducto cp = new CompraProducto();
                cp.setComprobante(comprobante);
                cp.setProducto(p);
                cp.setCantidad(r.getCantidad());
                cp.setImporte(r.getImporte());
                cpR.save(cp);
                guardados.putIfAbsent(p.getIdProducto(), cp);
                BigDecimal[] s = porProducto.computeIfAbsent(p.getIdProducto(), k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
                s[0] = s[0].add(r.getCantidad());
                s[1] = s[1].add(r.getImporte() == null ? BigDecimal.ZERO : r.getImporte());
            }
            recordar(r, p);
        }
        for (Map.Entry<Long, BigDecimal[]> e : porProducto.entrySet()) {
            Producto p = productos.get(e.getKey());
            String compra = comprobante.getSerie() + "-" + comprobante.getNumero();
            dS.mover(p, "INGRESO", e.getValue()[0], quien, "Compra " + compra);
            BigDecimal repartido = marcarAseo(p, e.getValue());
            if (repartido.signum() > 0) {
                dS.mover(p, "SALIDA", repartido, quien, "Para las listas de aseo, compra " + compra);
                CompraProducto primero = guardados.get(p.getIdProducto());
                primero.setRepartido(repartido);
                cpR.save(primero);
            }
        }
        marcarLista(comprobante.getListaCompra(), porProducto);
        return porProducto.size();
    }

    @Override
    @Transactional
    public void revertir(Comprobante comprobante, Users quien) {
        List<CompraProducto> lineas = cpR.findByComprobante_IdComprobante(comprobante.getIdComprobante());
        Set<Long> quitados = new HashSet<>();
        for (CompraProducto cp : lineas) {
            Producto p = cp.getProducto();
            BigDecimal hay = p.getStockEstimado() == null ? BigDecimal.ZERO : p.getStockEstimado();
            BigDecimal repartido = cp.getRepartido() == null ? BigDecimal.ZERO : cp.getRepartido();
            BigDecimal baja = hay.min(cp.getCantidad().subtract(repartido).max(BigDecimal.ZERO)); // si ya se usó una parte, no queda en negativo
            if (baja.signum() > 0) {
                dS.mover(p, "SALIDA", baja, quien, "Se anuló la compra " + comprobante.getSerie() + "-" + comprobante.getNumero());
            }
            quitados.add(p.getIdProducto());
        }
        cpR.deleteAll(lineas);
        cpR.flush();
        ListaCompra lista = comprobante.getListaCompra();
        if (lista != null && !Boolean.TRUE.equals(lista.getCerrada())) {
            quitados.removeAll(new HashSet<>(cpR.yaIngresados(lista.getIdLista())));
            for (ItemListaCompra i : ilcS.listarPorLista(lista.getIdLista())) {
                if (quitados.contains(i.getProducto().getIdProducto()) && "COMPRADO".equals(i.getEstado())) {
                    i.setEstado("PENDIENTE");
                    i.setPrecioUnitario(null);
                    ilcS.update(i);
                }
            }
        }
    }

    @Override
    public List<PrecioProductoDTO> ultimosPrecios() {
        return precios(cpR.ultimosPrecios());
    }

    @Override
    public List<PrecioProductoDTO> historialPrecios() {
        return precios(cpR.historialPrecios(LocalDate.now(ZoneId.of("America/Lima")).minusMonths(6)));
    }

    private static List<PrecioProductoDTO> precios(List<Object[]> filas) {
        return filas.stream().map(f -> {
            PrecioProductoDTO d = new PrecioProductoDTO();
            d.setIdProducto(((Number) f[0]).longValue());
            d.setPrecio((BigDecimal) f[1]);
            d.setFecha(f[2] instanceof java.sql.Date x ? x.toLocalDate() : (LocalDate) f[2]);
            d.setTienda((String) f[3]);
            return d;
        }).toList();
    }

    @Override
    public List<Long> yaIngresados(Long idLista) {
        return cpR.yaIngresados(idLista);
    }

    private void marcarLista(ListaCompra lista, Map<Long, BigDecimal[]> porProducto) {
        if (lista == null || Boolean.TRUE.equals(lista.getCerrada()) || porProducto.isEmpty()) {
            return;
        }
        for (ItemListaCompra i : ilcS.listarPorLista(lista.getIdLista())) {
            BigDecimal[] s = porProducto.get(i.getProducto().getIdProducto());
            if (s != null) {
                i.setEstado("COMPRADO");
                if (s[1].signum() > 0) {
                    i.setPrecioUnitario(s[1].divide(s[0], 2, RoundingMode.HALF_UP));
                }
                ilcS.update(i);
            }
        }
    }

    // Lo que las chicas pidieron en su lista de aseo se marca mientras alcance, primero la lista más antigua.
    // Devuelve cuánto es de ellas: no se queda en la despensa. La administración revisa y cierra cada lista como siempre
    private BigDecimal marcarAseo(Producto p, BigDecimal[] compra) {
        BigDecimal queda = compra[0];
        if (!"Aseo personal".equalsIgnoreCase(p.getCategoria()) || "Papel higiénico".equalsIgnoreCase(p.getNombre())) {
            return BigDecimal.ZERO;
        }
        for (ItemListaCompra i : ilcS.pendientesPersonales(p.getIdProducto())) {
            if (i.getCantidad().compareTo(queda) > 0) {
                continue;
            }
            queda = queda.subtract(i.getCantidad());
            i.setEstado("COMPRADO");
            if (compra[1].signum() > 0) {
                i.setPrecioUnitario(compra[1].divide(compra[0], 2, RoundingMode.HALF_UP));
            }
            ilcS.update(i);
        }
        return compra[0].subtract(queda);
    }

    // Lo que se confirma una vez no se vuelve a preguntar
    private void recordar(CompraProductoDTO r, Producto p) {
        // Por su código y por su nombre: así también se reconoce en una tienda que no imprime códigos
        for (String clave : claves(r)) {
            NombreProducto n = npR.findByClave(clave).orElseGet(NombreProducto::new);
            n.setClave(clave);
            n.setProducto(p);
            n.setContenido(p == null || r.getUnidades() == null || r.getUnidades().signum() <= 0 ? null
                    : r.getCantidad().divide(r.getUnidades(), 3, RoundingMode.HALF_UP));
            npR.save(n);
        }
    }

    private static List<String> claves(CompraProductoDTO r) {
        List<String> l = new ArrayList<>();
        if (r.getCodigo() != null) {
            l.add(r.getCodigo());
        }
        String t = normalizar(r.getTexto());
        if (t.length() >= 3) {
            l.add(t);
        }
        return l;
    }

    // Sin tildes, espacios ni la confusión del lector entre O y 0, I y 1
    static String normalizar(String t) {
        if (t == null) {
            return "";
        }
        String s = Normalizer.normalize(t, Normalizer.Form.NFD).toUpperCase().replaceAll("[^A-Z0-9]", "").replace('O', '0').replace('I', '1');
        return s.length() > 80 ? s.substring(0, 80) : s;
    }
}
