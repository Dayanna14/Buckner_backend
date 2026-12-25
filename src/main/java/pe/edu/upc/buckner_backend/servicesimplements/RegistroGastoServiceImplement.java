package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.dtos.GastoRegistradoDTO;
import pe.edu.upc.buckner_backend.dtos.RegistroGastoDTO;
import pe.edu.upc.buckner_backend.entities.*;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

// La foto crea el gasto (HU-107 y HU-108): comprobante + gasto + turno de compras en un solo paso
@Service
public class RegistroGastoServiceImplement implements IRegistroGastoService {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final IComprobanteService cS;
    private final IGastoService gS;
    private final ICategoriaGastoService cgS;
    private final IProveedorService pS;
    private final IPeriodoEconomicoService peS;
    private final IReporteMensualService rmS;
    private final IListaCompraService lcS;
    private final ITurnoService tS;
    private final IExcepcionTurnoService etS;
    private final ICompraProductoService cpS;

    // RUC de Buckner Perú: las facturas deben salir a su nombre
    @Value("${redbeca.ruc-residencia:20513860511}")
    private String rucResidencia;

    public RegistroGastoServiceImplement(IComprobanteService cS, IGastoService gS, ICategoriaGastoService cgS, IProveedorService pS,
                                         IPeriodoEconomicoService peS, IReporteMensualService rmS, IListaCompraService lcS,
                                         ITurnoService tS, IExcepcionTurnoService etS, ICompraProductoService cpS) {
        this.cpS = cpS;
        this.cS = cS;
        this.gS = gS;
        this.cgS = cgS;
        this.pS = pS;
        this.peS = peS;
        this.rmS = rmS;
        this.lcS = lcS;
        this.tS = tS;
        this.etS = etS;
    }

    @Override
    @Transactional
    public GastoRegistradoDTO registrar(RegistroGastoDTO dto, Users quienCompro) {
        LocalDate hoy = LocalDate.now(LIMA);
        if (dto.getFecha().isAfter(hoy)) {
            throw new BusinessException("La fecha del comprobante no puede ser de un día que todavía no llega.");
        }
        String mes = dto.getFecha().toString().substring(0, 7);
        if (rmS.mesAprobado(mes) || peS.buscarPorMes(mes).filter(p -> "CERRADO".equals(p.getEstado())).isPresent()) {
            throw new BusinessException("El mes de este comprobante ya está cerrado. Avísale a la administración.");
        }
        CategoriaGasto grupo = cgS.listId(dto.getIdCategoria())
                .filter(c -> Boolean.TRUE.equals(c.getActiva()))
                .orElseThrow(() -> new BusinessException("Elige en qué grupo va."));

        boolean deTienda = "F".equals(dto.getTipo()) || "B".equals(dto.getTipo());
        String serie = dto.getSerie() == null ? "" : dto.getSerie().trim().toUpperCase();
        String numero = dto.getNumero().trim().toUpperCase();
        if (deTienda && (serie.isEmpty() || dto.getRucEmisor() == null)) {
            throw new BusinessException(serie.isEmpty() ? "Escribe la serie del comprobante, por ejemplo F001." : "Escribe el RUC de la tienda.");
        }
        if ("R".equals(dto.getTipo()) && !numero.matches("^[0-9]{1,9}$")) {
            throw new BusinessException("El número del recibo solo lleva números.");
        }
        if (serie.isEmpty()) {
            serie = dto.getTipo(); // R y O no tienen serie: se guarda su tipo
        }

        Proveedor tienda = dto.getRucEmisor() == null ? null : pS.obtenerOCrear(dto.getRucEmisor(), dto.getRazonSocial());
        if (cS.existeDocumento(tienda == null ? null : tienda.getIdProveedor(), dto.getTipo(), serie, numero, null)) {
            throw new BusinessException("Este comprobante ya está subido. No se contará dos veces.");
        }

        ListaCompra lista = null;
        if (dto.getIdLista() != null) {
            lista = lcS.listId(dto.getIdLista())
                    .orElseThrow(() -> new ResourceNotFoundException("La lista de compra no existe."));
            if ("PERSONAL".equalsIgnoreCase(lista.getTipo())) {
                throw new BusinessException("Esa lista es personal: elige la compra de la casa.");
            }
        }

        Comprobante c = new Comprobante();
        c.setTipo(dto.getTipo());
        c.setSerie(serie);
        c.setNumero(numero);
        c.setFecha(dto.getFecha());
        c.setTotal(dto.getTotal());
        c.setFotoUrl(dto.getFotoUrl());
        c.setLeidoPorIa(Boolean.TRUE.equals(dto.getLeidoPorIa()));
        c.setProveedor(tienda);
        c.setEmisorNombre(tienda != null || dto.getRazonSocial() == null || dto.getRazonSocial().isBlank() ? null : dto.getRazonSocial().trim());
        c.setRucCliente(dto.getRucCliente());
        c.setListaCompra(lista);
        if (dto.getVuelto() != null) {
            c.setMontoRecibido(dto.getTotal().add(dto.getVuelto()));
        }
        c.setUsuario(quienCompro);
        c.setConfirmadoPor(quienCompro); // lo confirma quien compró: no espera otra aprobación (RN-136)
        cS.insert(c);

        Gasto g = new Gasto();
        g.setFecha(dto.getFecha());
        g.setConcepto(dto.getDetalle().trim());
        g.setMonto(dto.getTotal());
        g.setCategoria(grupo);
        g.setRegistradoPor(quienCompro);
        g.setEstado("REGISTRADO");
        g.setComprobante(c);
        gS.insert(g);

        GastoRegistradoDTO r = new GastoRegistradoDTO();
        r.setIdComprobante(c.getIdComprobante());
        r.setIdGasto(g.getIdGasto());
        r.setGrupo(grupo.getNombre());
        r.setCodigo(grupo.getCodigo());
        r.setFacturaCorrecta(!"F".equals(dto.getTipo()) || rucResidencia.equals(dto.getRucCliente()));
        r.setProductosEnDespensa(dto.getProductos() == null ? 0 : cpS.registrar(c, dto.getProductos(), quienCompro));
        r.setTurnoCerrado(lista != null && cerrarTurnoDeCompras(quienCompro, hoy));
        return r;
    }

    // Subir la boleta de la compra de la semana ya demuestra que compró: no hace falta tocar «Ya compré»
    private boolean cerrarTurnoDeCompras(Users u, LocalDate hoy) {
        List<Turno> turnos = tS.listarPendientesEntre(hoy.minusDays(6), hoy.plusDays(6)).stream()
                .filter(t -> "COMPRAS".equalsIgnoreCase(t.getTipoActividad()))
                .filter(t -> u.getId().equals(responsable(t).getId()))
                .toList();
        for (Turno t : turnos) {
            t.setEstado("CUMPLIDO");
            t.setFechaCumplido(LocalDateTime.now(LIMA));
            tS.update(t);
        }
        return !turnos.isEmpty();
    }

    private Users responsable(Turno t) {
        return etS.listarSustitucionesAprobadas(t.getIdTurno()).stream().findFirst().map(ExcepcionTurno::getSustituta).orElse(t.getUser());
    }
}
