package pe.edu.upc.buckner_backend.config;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import pe.edu.upc.buckner_backend.dtos.*;
import pe.edu.upc.buckner_backend.entities.*;

/**
 * Reglas para los casos en que ModelMapper no adivina solo de dónde sale un campo del DTO.
 * ModelMapperConfig (el de la miss) no se toca: aquí solo se le dice al mismo ModelMapper,
 * una vez al iniciar, el origen de esos campos. Así en los controllers siempre se usa
 * modelMapper.map(entidad, XDTO.class) y nunca se arma el DTO a mano.
 *
 * Cómo se escribe cada regla:
 *   emptyTypeMap(Origen, Destino)          -> mapa vacío, sin que ModelMapper adivine todavía
 *   .addMappings(m -> m.map(origen, set))  -> los campos que se le indican
 *   .implicitMappings()                    -> el resto de campos los adivina como siempre
 */
@Component
public class ModelMapperReglas {

    public ModelMapperReglas(ModelMapper modelMapper) {

        // ---------- Campos que ModelMapper confunde con el id propio (lanzaba error de ambigüedad) ----------

        // idReporte podía salir de idAprobacionReporte o de reporte.idReporte
        modelMapper.emptyTypeMap(AprobacionReporte.class, AprobacionReporteDTO.class)
                .addMappings(m -> m.map(src -> src.getReporte().getIdReporte(), AprobacionReporteDTO::setIdReporte))
                .implicitMappings();

        // idGrupo e idZona podían salir de idGrupoZona
        modelMapper.emptyTypeMap(GrupoLimpiezaZona.class, GrupoLimpiezaZonaDTO.class)
                .addMappings(m -> {
                    m.map(src -> src.getGrupo().getIdGrupo(), GrupoLimpiezaZonaDTO::setIdGrupo);
                    m.map(src -> src.getZona().getIdZona(), GrupoLimpiezaZonaDTO::setIdZona);
                })
                .implicitMappings();

        // idGasto podía salir de idHistorialGasto o de gasto.idGasto
        modelMapper.emptyTypeMap(HistorialGasto.class, HistorialGastoDTO.class)
                .addMappings(m -> m.map(src -> src.getGasto().getIdGasto(), HistorialGastoDTO::setIdGasto))
                .implicitMappings();

        // idAviso e idUsuario podían salir de aviso.usuario.id o de usuario.id
        modelMapper.emptyTypeMap(HistorialAviso.class, HistorialAvisoDTO.class)
                .addMappings(m -> {
                    m.map(src -> src.getAviso().getIdAviso(), HistorialAvisoDTO::setIdAviso);
                    m.map(src -> src.getUsuario().getId(), HistorialAvisoDTO::setIdUsuario);
                    m.map(src -> src.getUsuario().getApodo(), HistorialAvisoDTO::setApodoUsuario);
                })
                .implicitMappings();

        // idProducto e idRestriccion podían salir de idProductoRestriccion
        modelMapper.emptyTypeMap(ProductoRestriccion.class, ProductoRestriccionDTO.class)
                .addMappings(m -> {
                    m.map(src -> src.getProducto().getIdProducto(), ProductoRestriccionDTO::setIdProducto);
                    m.map(src -> src.getRestriccion().getIdRestriccion(), ProductoRestriccionDTO::setIdRestriccion);
                })
                .implicitMappings();

        // ---------- Campos que ModelMapper llenaba mal o dejaba en null ----------

        // Comprobante: el RUC y el nombre de la tienda están dentro de proveedor, y "tipo" también existe en la lista
        modelMapper.emptyTypeMap(Comprobante.class, ComprobanteDTO.class)
                .addMappings(m -> {
                    m.map(Comprobante::getTipo, ComprobanteDTO::setTipo);
                    m.map(Comprobante::getRucCliente, ComprobanteDTO::setRucCliente);
                    m.map(src -> src.getProveedor().getIdProveedor(), ComprobanteDTO::setIdProveedor);
                    m.map(src -> src.getProveedor().getRuc(), ComprobanteDTO::setRucEmisor);
                    m.map(src -> src.getProveedor().getRazonSocial(), ComprobanteDTO::setRazonSocial);
                })
                .implicitMappings();

        // Al registrar, la tienda la busca o la crea el controller con el RUC
        modelMapper.emptyTypeMap(ComprobanteDTO.class, Comprobante.class)
                .addMappings(m -> m.skip(Comprobante::setProveedor))
                .implicitMappings();

        // La lista y el producto los pone el controller: «nombreProducto» y «unidadProducto» se confundían con producto.compra
        modelMapper.emptyTypeMap(ItemListaCompraDTO.class, ItemListaCompra.class)
                .addMappings(m -> {
                    m.skip(ItemListaCompra::setListaCompra);
                    m.skip(ItemListaCompra::setProducto);
                })
                .implicitMappings();

        // La relación se llama "user", pero el DTO dice idUsuario
        modelMapper.emptyTypeMap(Turno.class, TurnoDTO.class)
                .addMappings(m -> m.map(src -> src.getUser().getId(), TurnoDTO::setIdUsuario))
                .implicitMappings();

        modelMapper.emptyTypeMap(ParticipacionActividad.class, ParticipacionActividadDTO.class)
                .addMappings(m -> m.map(src -> src.getUser().getId(), ParticipacionActividadDTO::setIdUsuario))
                .implicitMappings();

        modelMapper.emptyTypeMap(PeriodoDelegada.class, PeriodoDelegadaDTO.class)
                .addMappings(m -> m.map(src -> src.getUser().getId(), PeriodoDelegadaDTO::setIdUsuario))
                .implicitMappings();

        modelMapper.emptyTypeMap(RestriccionAlimentaria.class, RestriccionAlimentariaDTO.class)
                .addMappings(m -> m.map(src -> src.getUser().getId(), RestriccionAlimentariaDTO::setIdUsuario))
                .implicitMappings();

        // Pendientes de la casa: hay tres usuarias en la misma fila (reportó, responsable y quien lo resolvió)
        modelMapper.emptyTypeMap(PendienteCasa.class, PendienteCasaDTO.class)
                .addMappings(m -> {
                    m.map(PendienteCasa::getIdPendiente, PendienteCasaDTO::setIdPendiente);
                    m.map(src -> src.getReportadoPor().getId(), PendienteCasaDTO::setIdReportadoPor);
                    m.map(src -> src.getReportadoPor().getApodo(), PendienteCasaDTO::setApodoReportadoPor);
                    m.map(src -> src.getResponsable().getId(), PendienteCasaDTO::setIdResponsable);
                    m.map(src -> src.getResponsable().getApodo(), PendienteCasaDTO::setApodoResponsable);
                    m.map(src -> src.getResueltoPor().getId(), PendienteCasaDTO::setIdResueltoPor);
                    m.map(src -> src.getResueltoPor().getApodo(), PendienteCasaDTO::setApodoResueltoPor);
                })
                .implicitMappings();

        modelMapper.emptyTypeMap(RespuestaPendiente.class, RespuestaPendienteDTO.class)
                .addMappings(m -> {
                    m.map(RespuestaPendiente::getIdRespuesta, RespuestaPendienteDTO::setIdRespuesta);
                    m.map(RespuestaPendiente::getRespuesta, RespuestaPendienteDTO::setRespuesta);
                    m.map(RespuestaPendiente::getFechaVisto, RespuestaPendienteDTO::setFechaVisto);
                    m.map(RespuestaPendiente::getFechaRespuesta, RespuestaPendienteDTO::setFechaRespuesta);
                    m.map(src -> src.getPendiente().getIdPendiente(), RespuestaPendienteDTO::setIdPendiente);
                    m.map(src -> src.getUsuario().getId(), RespuestaPendienteDTO::setIdUsuario);
                    m.map(src -> src.getUsuario().getApodo(), RespuestaPendienteDTO::setApodoUsuario);
                })
                .implicitMappings();

        // idItem salía del id de la revisión, no del ítem revisado
        modelMapper.emptyTypeMap(RevisionItem.class, RevisionItemDTO.class)
                .addMappings(m -> m.map(src -> src.getItemRevision().getIdItem(), RevisionItemDTO::setIdItem))
                .implicitMappings();

        // El plato está dentro de versionReceta: ModelMapper tomaba otro id y no encontraba el número de versión
        modelMapper.emptyTypeMap(IngredientePlato.class, IngredientePlatoDTO.class)
                .addMappings(m -> {
                    m.map(src -> src.getVersionReceta().getPlato().getIdPlato(), IngredientePlatoDTO::setIdPlato);
                    m.map(src -> src.getVersionReceta().getVersion(), IngredientePlatoDTO::setNumeroVersion);
                })
                .implicitMappings();

        // Igual en el plato del menú: idMenu e idPlato salían del idPlatoMenu
        modelMapper.emptyTypeMap(PlatoMenu.class, PlatoMenuDTO.class)
                .addMappings(m -> {
                    m.map(src -> src.getMenu().getIdMenuSemanal(), PlatoMenuDTO::setIdMenu);
                    m.map(src -> src.getVersionReceta().getPlato().getIdPlato(), PlatoMenuDTO::setIdPlato);
                    m.map(src -> src.getVersionReceta().getPlato().getNombre(), PlatoMenuDTO::setNombrePlato);
                    m.map(src -> src.getVersionReceta().getPlato().getTipoProteina(), PlatoMenuDTO::setTipoProteina);
                    m.map(src -> src.getVersionReceta().getVersion(), PlatoMenuDTO::setNumeroVersion);
                })
                .implicitMappings();

        // DTO -> entidad: idVersion del DTO se confundía con menu.version. El menú y la versión
        // los busca el controller por id (como la miss hace con review.setMovie), así que se omiten aquí
        modelMapper.emptyTypeMap(PlatoMenuDTO.class, PlatoMenu.class)
                .addMappings(m -> {
                    m.skip(PlatoMenu::setMenu);
                    m.skip(PlatoMenu::setVersionReceta);
                })
                .implicitMappings();
    }
}
