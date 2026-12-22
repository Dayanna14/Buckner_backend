package pe.edu.upc.buckner_backend.automatizaciones;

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
 * persona x personas; por comprar = necesaria - lo contado en el último inventario CERRADO).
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

    public GeneradorListaCompra(IMenuSemanalService msS, IPlatoMenuService pmS, IIngredientePlatoService ipS,
                                IListaCompraService lcS, IItemListaCompraService ilcS, IProductoService pS,
                                ITurnoService tS) {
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
        if (personas <= 0) {
            throw new BusinessException("El número de personas debe ser mayor que cero.");
        }
        LocalDate domingoCompra = menu.getFechaInicio().minusDays(1);

        // Responsable: quien tiene el turno de COMPRAS de ese domingo (RN-70)
        Users responsable = tS.listarPorRangoFechas(domingoCompra, domingoCompra).stream()
                .filter(t -> "COMPRAS".equalsIgnoreCase(t.getTipoActividad()) && t.getUser() != null)
                .map(Turno::getUser)
                .findFirst()
                .orElse(null);
        // CA-HU050-08: genera la responsable de compras, la delegada o una administradora
        boolean autorizada = solicitante.getRoles().stream()
                .anyMatch(rol -> rol.getRol().equals("ADMIN") || rol.getRol().equals("DELEGADA"))
                || (responsable != null && responsable.getId().equals(solicitante.getId()));
        if (!autorizada) {
            throw new BusinessException("Solo la responsable de compras del " + domingoCompra
                    + ", la delegada o una administradora pueden generar esta lista.");
        }

        // CA-HU050-07: no se duplica la lista semanal de ese domingo
        for (ListaCompra l : lcS.list()) {
            if (domingoCompra.equals(l.getFecha()) && "SEMANAL".equalsIgnoreCase(l.getTipo())) {
                throw new BusinessException("Ya existe la lista SEMANAL del " + domingoCompra + " (id "
                        + l.getIdLista() + "). Modifícala en /api/items-lista en lugar de generar otra.");
            }
        }

        ListaCompra lista = new ListaCompra();
        lista.setFecha(domingoCompra);
        lista.setTipo("SEMANAL");
        lista.setCerrada(false);
        lista.setUsuario(responsable != null ? responsable : solicitante);
        lcS.insert(lista);

        // Columnas de calcularCompra: 0 id_producto, 1 nombre, 2 unidad, 3 necesaria, 4 contada, 5 por_comprar, 6 verificado
        for (Object[] fila : lcS.calcularCompra(menu.getIdMenuSemanal(), personas)) {
            BigDecimal porComprar = (BigDecimal) fila[5];
            if (porComprar.signum() > 0) {
                ItemListaCompra item = new ItemListaCompra();
                item.setListaCompra(lista);
                item.setProducto(pS.listId(((Number) fila[0]).longValue()).orElseThrow());
                item.setCantidad(porComprar);
                item.setEstado("PENDIENTE");
                ilcS.insert(item);
            }
        }
        return lista;
    }
}
