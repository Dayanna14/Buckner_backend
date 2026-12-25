package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class DespensaServiceImplement implements IDespensaService {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final IProductoService pS;
    private final IMovimientoInventarioService miS;
    private final IPlatoMenuService pmS;
    private final IIngredientePlatoService ipS;
    private final IUsersService uS;
    private final IListaCompraService lcS;
    private final IItemListaCompraService ilcS;
    private final ITurnoService tS;

    public DespensaServiceImplement(IProductoService pS, IMovimientoInventarioService miS, IPlatoMenuService pmS, IIngredientePlatoService ipS,
                                    IUsersService uS, IListaCompraService lcS, IItemListaCompraService ilcS, ITurnoService tS) {
        this.pS = pS;
        this.miS = miS;
        this.pmS = pmS;
        this.ipS = ipS;
        this.uS = uS;
        this.lcS = lcS;
        this.ilcS = ilcS;
        this.tS = tS;
    }

    @Override
    @Transactional
    public void mover(Producto p, String tipo, BigDecimal cantidad, Users quien, String nota) {
        BigDecimal hay = stock(p);
        p.setStockEstimado(switch (tipo) {
            case "INGRESO" -> hay.add(cantidad);
            case "SALIDA" -> hay.subtract(cantidad);
            default -> cantidad;
        });
        pS.update(p);
        MovimientoInventario m = new MovimientoInventario();
        m.setProducto(p);
        m.setTipo(tipo);
        m.setCantidad(cantidad);
        m.setFecha(LocalDateTime.now(LIMA));
        m.setUsuario(quien);
        m.setObservacion(nota.length() > 300 ? nota.substring(0, 300) : nota);
        miS.insert(m);
    }

    @Override
    @Transactional
    public List<String> descontarCocina(LocalDate fecha, Users quien) {
        String marca = marcaCocina(fecha);
        List<PlatoMenu> platos = pmS.listarPorRangoFechas(fecha, fecha).stream()
                .filter(pm -> List.of("APROBADO", "PUBLICADO").contains(pm.getMenu().getEstado()))
                .toList();
        // Si cocinaron dos, la comida del día se descuenta una sola vez
        if (platos.isEmpty() || miS.existeConNota(marca)) {
            return List.of();
        }
        BigDecimal personas = BigDecimal.valueOf(uS.listarBeneficiariasActivas().size());
        Map<Long, BigDecimal> usado = new LinkedHashMap<>();
        Map<Long, Producto> productos = new HashMap<>();
        Set<String> nombres = new LinkedHashSet<>();
        for (PlatoMenu pm : platos) {
            for (IngredientePlato i : ipS.listarPorVersion(pm.getVersionReceta().getIdVersion())) {
                productos.put(i.getProducto().getIdProducto(), i.getProducto());
                usado.merge(i.getProducto().getIdProducto(), i.getCantidadPorPersona().multiply(personas), BigDecimal::add);
                nombres.add(pm.getVersionReceta().getPlato().getNombre());
            }
        }
        List<String> r = List.copyOf(nombres);
        for (Map.Entry<Long, BigDecimal> e : usado.entrySet()) {
            Producto p = productos.get(e.getKey());
            BigDecimal baja = e.getValue().min(stock(p)); // lo anotado puede ser menos de lo que había: nunca queda en negativo
            if (baja.signum() > 0) {
                mover(p, "SALIDA", baja, quien, marca + ": " + String.join(", ", r));
            }
        }
        return r;
    }

    // La consulta calcularCompra busca esta misma marca para no contar dos veces un día ya cocinado
    static String marcaCocina(LocalDate fecha) {
        return "Cocina del " + fecha;
    }

    @Override
    @Transactional
    public void seAcabo(Producto p, Users quien) {
        if (stock(p).signum() > 0) {
            mover(p, "AJUSTE", BigDecimal.ZERO, quien, "Avisó que se acabó");
        }
        switch (p.getCompra()) {
            case "MAKRO" -> pedirEnMakro(p, cuantoComprar(p), quien);
            case "MERCADO" -> pedir(proximaLista(quien), p, cuantoComprar(p));
            default -> { } // lo de las celebraciones no se repone
        }
    }

    // Agrega a la lista, o sube la cantidad si pedían menos
    private void pedir(ListaCompra lista, Producto p, BigDecimal cantidad) {
        ItemListaCompra item = ilcS.listarPorLista(lista.getIdLista()).stream()
                .filter(i -> i.getProducto().getIdProducto().equals(p.getIdProducto()))
                .findFirst().orElse(null);
        if (item == null) {
            item = new ItemListaCompra();
            item.setListaCompra(lista);
            item.setProducto(p);
            item.setCantidad(cantidad);
            item.setEstado("PENDIENTE");
            ilcS.insert(item);
        } else if (!"PENDIENTE".equals(item.getEstado()) || item.getCantidad().compareTo(cantidad) < 0) {
            item.setCantidad(item.getCantidad().max(cantidad));
            item.setEstado("PENDIENTE"); // si ya se había comprado, se volvió a acabar
            ilcS.update(item);
        }
    }

    @Override
    @Transactional
    public void pedirEnMakro(Producto p, BigDecimal cantidad, Users quien) {
        pedir(proximaMakro(quien), p, redondear(cantidad, p.getUnidad()));
    }

    @Override
    @Transactional
    public ListaCompra armarMakro(Users quien) {
        LocalDate hoy = LocalDate.now(LIMA);
        ListaCompra lista = proximaMakro(quien);
        // Lo que pidieron las recetas de las últimas 4 semanas, llevado a 30 días
        Map<Long, BigDecimal> recetas = new HashMap<>();
        BigDecimal personas = BigDecimal.valueOf(uS.listarBeneficiariasActivas().size());
        for (Object[] f : pmS.porPersonaEntre(hoy.minusDays(28), hoy.minusDays(1))) {
            recetas.put(((Number) f[0]).longValue(), ((BigDecimal) f[1]).multiply(personas).multiply(new BigDecimal(30)).divide(new BigDecimal(28), 3, RoundingMode.HALF_UP));
        }
        // Y lo que de verdad salió de la despensa en 30 días (también limpieza y desayunos)
        Map<Long, BigDecimal> gastado = new HashMap<>();
        for (Object[] f : miS.gastadoDesde(hoy.minusDays(30))) {
            gastado.put(((Number) f[0]).longValue(), (BigDecimal) f[1]);
        }
        for (Producto p : pS.list()) {
            if (Boolean.FALSE.equals(p.getActivo()) || !"MAKRO".equals(p.getCompra()) || esDeCadaChica(p)) {
                continue;
            }
            BigDecimal alMes = gastado.getOrDefault(p.getIdProducto(), BigDecimal.ZERO)
                    .max(recetas.getOrDefault(p.getIdProducto(), BigDecimal.ZERO));
            if (p.getConsumoDiario() != null) {
                alMes = alMes.max(p.getConsumoDiario().multiply(new BigDecimal(30)));
            }
            BigDecimal falta = alMes.subtract(stock(p));
            if (falta.signum() > 0) {
                pedir(lista, p, redondear(falta, p.getUnidad()));
            } else if (alMes.signum() == 0 && p.getStockMinimo() != null && stock(p).compareTo(p.getStockMinimo()) <= 0) {
                pedir(lista, p, redondear(cuantoComprar(p), p.getUnidad())); // no se sabe cuánto se gasta, pero queda poco
            }
        }
        return lista;
    }

    // Su aseo lo pide cada una en «Mi lista de aseo»
    static boolean esDeCadaChica(Producto p) {
        return "Aseo personal".equalsIgnoreCase(p.getCategoria()) && !"Papel higiénico".equalsIgnoreCase(p.getNombre());
    }

    // Como se vende: medio kilo, 100 gramos o unidades enteras, siempre hacia arriba
    public static BigDecimal redondear(BigDecimal q, String unidad) {
        BigDecimal paso = switch (unidad.toLowerCase()) {
            case "g", "ml" -> new BigDecimal("100");
            case "kg", "l" -> new BigDecimal("0.5");
            default -> BigDecimal.ONE;
        };
        return q.divide(paso, 0, RoundingMode.CEILING).multiply(paso);
    }

    // La compra de Makro que todavía no se hace. Se va la primera semana del mes o cuando llega el dinero
    private ListaCompra proximaMakro(Users quien) {
        LocalDate hoy = LocalDate.now(LIMA);
        List<ListaCompra> makro = lcS.list().stream().filter(l -> "MAKRO".equalsIgnoreCase(l.getTipo())).toList();
        Optional<ListaCompra> porHacer = makro.stream()
                .filter(l -> !Boolean.TRUE.equals(l.getCerrada()))
                .filter(l -> ilcS.listarPorLista(l.getIdLista()).stream().noneMatch(i -> "COMPRADO".equals(i.getEstado())))
                .max(Comparator.comparing(ListaCompra::getFecha));
        if (porHacer.isPresent()) {
            return porHacer.get();
        }
        boolean yaFueron = makro.stream().anyMatch(l -> YearMonth.from(l.getFecha()).equals(YearMonth.from(hoy)));
        ListaCompra l = new ListaCompra();
        l.setFecha(hoy.getDayOfMonth() <= 7 && !yaFueron ? hoy : hoy.plusMonths(1).withDayOfMonth(1));
        l.setTipo("MAKRO");
        l.setCerrada(false);
        l.setUsuario(uS.buscarPorRolYEstado("ADMIN", true).stream().findFirst().orElse(quien));
        lcS.insert(l);
        return l;
    }

    // La del domingo más cercano. Si esa compra ya se cerró, la del siguiente
    private ListaCompra proximaLista(Users quien) {
        LocalDate hoy = LocalDate.now(LIMA);
        LocalDate domingo = hoy.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        List<ListaCompra> semanales = lcS.list().stream()
                .filter(l -> "SEMANAL".equalsIgnoreCase(l.getTipo()) && !l.getFecha().isBefore(hoy))
                .sorted(Comparator.comparing(ListaCompra::getFecha))
                .toList();
        while (true) {
            LocalDate hasta = domingo;
            List<ListaCompra> deEsa = semanales.stream()
                    .filter(l -> !l.getFecha().isAfter(hasta) && l.getFecha().isAfter(hasta.minusDays(7)))
                    .toList();
            Optional<ListaCompra> abierta = deEsa.stream().filter(l -> !Boolean.TRUE.equals(l.getCerrada())).findFirst();
            if (abierta.isPresent()) {
                return abierta.get();
            }
            if (deEsa.isEmpty()) {
                return nuevaLista(domingo, quien);
            }
            domingo = domingo.plusDays(7);
        }
    }

    // La lista de ese domingo, a nombre de quien compra. Al aprobar el menú se completa la misma
    private ListaCompra nuevaLista(LocalDate domingo, Users quien) {
        ListaCompra l = new ListaCompra();
        l.setFecha(domingo);
        l.setTipo("SEMANAL");
        l.setCerrada(false);
        l.setUsuario(tS.listarPorRangoFechas(domingo, domingo).stream()
                .filter(t -> "COMPRAS".equalsIgnoreCase(t.getTipoActividad()) && t.getUser() != null)
                .map(Turno::getUser).findFirst().orElse(quien));
        lcS.insert(l);
        return l;
    }

    // Lo mismo que la última vez; si nunca se compró, su mínimo
    private BigDecimal cuantoComprar(Producto p) {
        return ilcS.list().stream()
                .filter(i -> i.getProducto().getIdProducto().equals(p.getIdProducto()) && !"PERSONAL".equalsIgnoreCase(i.getListaCompra().getTipo()))
                .max(Comparator.comparing(i -> i.getListaCompra().getFecha()))
                .map(ItemListaCompra::getCantidad)
                .orElseGet(() -> p.getStockMinimo() != null && p.getStockMinimo().signum() > 0 ? p.getStockMinimo()
                        : new BigDecimal(List.of("g", "ml").contains(p.getUnidad().toLowerCase()) ? "500" : "1"));
    }

    private static BigDecimal stock(Producto p) {
        return p.getStockEstimado() == null ? BigDecimal.ZERO : p.getStockEstimado();
    }
}
