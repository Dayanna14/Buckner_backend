package pe.edu.upc.buckner_backend.automatizaciones;

import pe.edu.upc.buckner_backend.servicesimplements.DespensaServiceImplement;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * HU-050 y HU-051: crea la lista SEMANAL a partir de un menú APROBADO o PUBLICADO (RN-63 a RN-71).
 * Las cantidades salen de la consulta calcularCompra del repositorio de listas (necesaria = cantidad por
 * persona x personas; por comprar = necesaria - lo que hay hoy en la despensa).
 * Aquí solo se guardan como ítems PENDIENTE los productos con cantidad por comprar mayor que cero.
 * La lista queda con fecha del domingo anterior a la semana (RN-72) y a nombre de la responsable de COMPRAS.
 */
@Component
public class GeneradorListaCompra {

    private final IMenuSemanalService msS;
    private final IPlatoMenuService pmS;
    private final IIngredientePlatoService ipS;
    private final IListaCompraService lcS;
    private final IItemListaCompraService ilcS;
    private final IProductoService pS;
    private final ITurnoService tS;
    private final IUsersService uS;
    private final INotificacionService nS;
    private final IDespensaService dS;

    public GeneradorListaCompra(IMenuSemanalService msS, IPlatoMenuService pmS, IIngredientePlatoService ipS,
                                IListaCompraService lcS, IItemListaCompraService ilcS, IProductoService pS,
                                ITurnoService tS, IUsersService uS, INotificacionService nS, IDespensaService dS) {
        this.dS = dS;
        this.uS = uS;
        this.nS = nS;
        this.msS = msS;
        this.pmS = pmS;
        this.ipS = ipS;
        this.lcS = lcS;
        this.ilcS = ilcS;
        this.pS = pS;
        this.tS = tS;
    }

    // Valida el menú y devuelve el domingo de compra (lo usa también la consulta de cálculo)
    public MenuSemanal menuParaCompra(Long idMenuSemanal) {
        MenuSemanal menu = msS.listId(idMenuSemanal)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el menú semanal con el id: " + idMenuSemanal));
        // CA-HU050-04: solo menús aprobados
        if (!"APROBADO".equals(menu.getEstado()) && !"PUBLICADO".equals(menu.getEstado())) {
            throw new BusinessException("El menú está " + menu.getEstado()
                    + ". La lista automática solo se genera desde un menú APROBADO o PUBLICADO.");
        }
        List<PlatoMenu> platos = pmS.listarPorMenu(menu.getIdMenuSemanal());
        if (platos.isEmpty()) {
            throw new BusinessException("El menú no tiene platos asignados.");
        }
        for (PlatoMenu pm : platos) {
            // CA-HU050-05: no se presenta una lista incompleta como definitiva
            if (ipS.listarPorVersion(pm.getVersionReceta().getIdVersion()).isEmpty()) {
                throw new BusinessException("El plato " + pm.getVersionReceta().getPlato().getNombre() + " del "
                        + pm.getFecha() + " no tiene ingredientes registrados. Complétalos antes de generar la lista.");
            }
        }
        return menu;
    }

    @Transactional
    public ListaCompra generar(Long idMenuSemanal, int personas, Users solicitante) {
        MenuSemanal menu = menuParaCompra(idMenuSemanal);
        LocalDate domingoCompra = menu.getFechaInicio().minusDays(1);

        Users responsable = responsableDe(domingoCompra);
        // CA-HU050-08: genera la responsable de compras, la delegada o una administradora
        boolean autorizada = solicitante.getRoles().stream()
                .anyMatch(rol -> rol.getRol().equals("ADMIN") || rol.getRol().equals("DELEGADA"))
                || (responsable != null && responsable.getId().equals(solicitante.getId()));
        if (!autorizada) {
            throw new BusinessException("Solo la responsable de compras del " + domingoCompra
                    + ", la delegada o una administradora pueden generar esta lista.");
        }

        return completar(menu, personas, responsable != null ? responsable : solicitante);
    }

    // Al aprobar el menú la lista se arma sola (RN: menú aprobado crea la lista)
    @Transactional
    public ListaCompra alAprobar(Long idMenuSemanal, Users quienAprobo) {
        MenuSemanal menu = menuParaCompra(idMenuSemanal);
        LocalDate domingo = menu.getFechaInicio().minusDays(1);
        Users compra = responsableDe(domingo);
        ListaCompra lista = completar(menu, uS.listarBeneficiariasActivas().size(), compra != null ? compra : quienAprobo);
        if (compra != null) {
            nS.notificar(compra, "COMPRA", "La lista de compras del " + domingo.getDayOfMonth() + "/" + domingo.getMonthValue()
                    + " ya está lista. Mírala antes de ir a comprar.", lista.getIdLista());
        }
        return lista;
    }

    // CA-HU050-07: hay una sola lista SEMANAL por domingo. Si ya existe (porque avisaron que algo se acabó o la armaron a mano),
    // se completa: agrega lo que falta y sube cantidades, sin bajar ni tocar lo ya comprado.
    private ListaCompra completar(MenuSemanal menu, int personas, Users duena) {
        if (personas <= 0) {
            throw new BusinessException("El número de personas debe ser mayor que cero.");
        }
        LocalDate domingo = menu.getFechaInicio().minusDays(1);
        ListaCompra lista = lcS.list().stream()
                .filter(l -> domingo.equals(l.getFecha()) && "SEMANAL".equalsIgnoreCase(l.getTipo()))
                .findFirst().orElse(null);
        if (lista != null && Boolean.TRUE.equals(lista.getCerrada())) {
            throw new BusinessException("La lista de compras del " + domingo + " ya está cerrada.");
        }
        Map<Long, ItemListaCompra> ya = new HashMap<>();
        if (lista == null) {
            lista = new ListaCompra();
            lista.setFecha(domingo);
            lista.setTipo("SEMANAL");
            lista.setCerrada(false);
            lista.setUsuario(duena);
            lcS.insert(lista);
        } else {
            ilcS.listarPorLista(lista.getIdLista()).forEach(i -> ya.put(i.getProducto().getIdProducto(), i));
        }

        List<String> deMakro = new ArrayList<>();
        // Columnas de calcularCompra: 0 id_producto, 1 nombre, 2 unidad, 3 necesaria, 4 hay, 5 por_comprar, 6 verificado
        for (Object[] fila : lcS.calcularCompra(menu.getIdMenuSemanal(), personas)) {
            BigDecimal porComprar = (BigDecimal) fila[5];
            if (porComprar.signum() <= 0) {
                continue;
            }
            Producto producto = pS.listId(((Number) fila[0]).longValue()).orElseThrow();
            if ("MAKRO".equals(producto.getCompra())) {
                // Lo del mes no va al mercado: se pide en Makro y la administración se entera
                dS.pedirEnMakro(producto, porComprar, duena);
                deMakro.add(producto.getNombre());
                continue;
            }
            porComprar = DespensaServiceImplement.redondear(porComprar, producto.getUnidad()); // nadie compra 10.8 huevos
            ItemListaCompra item = ya.get(producto.getIdProducto());
            if (item == null) {
                item = new ItemListaCompra();
                item.setListaCompra(lista);
                item.setProducto(producto);
                item.setCantidad(porComprar);
                item.setEstado("PENDIENTE");
                ilcS.insert(item);
            } else if ("PENDIENTE".equals(item.getEstado()) && item.getCantidad().compareTo(porComprar) < 0) {
                item.setCantidad(porComprar);
                ilcS.update(item);
            }
        }
        if (!deMakro.isEmpty()) {
            String nombres = String.join(", ", deMakro.subList(0, Math.min(6, deMakro.size()))) + (deMakro.size() > 6 ? " y " + (deMakro.size() - 6) + " más" : "");
            for (Users u : uS.buscarPorRolYEstado("ADMIN", true)) {
                nS.notificar(u, "COMPRA", "Al menú del " + menu.getFechaInicio().getDayOfMonth() + "/" + menu.getFechaInicio().getMonthValue()
                        + " le falta de Makro: " + nombres + ". Ya está en la lista de Makro.", menu.getIdMenuSemanal());
            }
        }
        return lista;
    }

    // Quien tiene el turno de COMPRAS de ese domingo (RN-70)
    private Users responsableDe(LocalDate domingo) {
        return tS.listarPorRangoFechas(domingo, domingo).stream()
                .filter(t -> "COMPRAS".equalsIgnoreCase(t.getTipoActividad()) && t.getUser() != null)
                .map(Turno::getUser)
                .findFirst()
                .orElse(null);
    }
}
