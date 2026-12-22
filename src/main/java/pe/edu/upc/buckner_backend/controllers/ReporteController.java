package pe.edu.upc.buckner_backend.controllers;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.*;
import pe.edu.upc.buckner_backend.servicesinterfaces.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Consultas de seguimiento y apoyo a decisiones (RF-142 y RF-145 a RF-154, EP-13).
// Igual que /queries de la miss: el repositorio devuelve Object[] y aquí se pasa a un DTO.
@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/reportes")
public class ReporteController {
    private final IEntregaLimpiezaService eS;
    private final ITurnoService tS;
    private final IProductoService pS;
    private final IMovimientoInventarioService miS;
    private final IGastoService gS;
    private final IComprobanteService cS;
    private final IRendicionCompraService rcS;
    private final IUsersService uS;

    public ReporteController(IEntregaLimpiezaService eS, ITurnoService tS, IProductoService pS,
                             IMovimientoInventarioService miS, IGastoService gS, IComprobanteService cS,
                             IRendicionCompraService rcS, IUsersService uS) {
        this.eS = eS;
        this.tS = tS;
        this.pS = pS;
        this.miS = miS;
        this.gS = gS;
        this.cS = cS;
        this.rcS = rcS;
        this.uS = uS;
    }

    // Gasto de compras por mes y tipo de lista (lo usa la pantalla de inicio)
    @GetMapping("/gasto-por-mes")
    public ResponseEntity<List<GastoMensualDTO>> gastoPorMes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<GastoMensualDTO> lista = cS.gastoPorMesYTipo(inicio, fin)
                .stream()
                .map(item -> {
                    GastoMensualDTO dto = new GastoMensualDTO();
                    dto.setMes((String) item[0]);
                    dto.setTipo((String) item[1]);
                    dto.setGasto((BigDecimal) item[2]);
                    dto.setFacturas(((Number) item[3]).longValue());
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-146: turnos de limpieza con más rechazos (lo usa la pantalla de entregas)
    @GetMapping("/desacuerdos-limpieza")
    public ResponseEntity<List<RechazoTurnoDTO>> desacuerdosLimpieza() {
        List<RechazoTurnoDTO> lista = eS.contarRechazosPorTurno()
                .stream()
                .map(item -> {
                    RechazoTurnoDTO dto = new RechazoTurnoDTO();
                    dto.setIdTurno(((Number) item[0]).longValue());
                    dto.setRechazos(((Number) item[1]).longValue());
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-146: áreas con rechazos recurrentes
    @GetMapping("/rechazos-por-area")
    public ResponseEntity<List<ContarDTO>> rechazosPorArea() {
        List<ContarDTO> lista = eS.contarRechazosPorArea()
                .stream()
                .map(item -> {
                    ContarDTO dto = new ContarDTO();
                    dto.setName((String) item[0]);
                    dto.setQuantity(((Number) item[1]).intValue());
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-145 / HU-100: entregas de limpieza atrasadas
    @GetMapping("/entregas-atrasadas")
    public ResponseEntity<List<EntregaAtrasadaDTO>> entregasAtrasadas() {
        List<EntregaAtrasadaDTO> lista = eS.listarAtrasadas()
                .stream()
                .map(item -> {
                    EntregaAtrasadaDTO dto = new EntregaAtrasadaDTO();
                    dto.setIdEntrega(((Number) item[0]).longValue());
                    dto.setIdTurno(((Number) item[1]).longValue());
                    dto.setResponsable((String) item[2]);
                    dto.setArea((String) item[3]);
                    dto.setEstado((String) item[4]);
                    dto.setFechaLimite((LocalDateTime) item[5]);
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-147 / HU-101: distribución de responsabilidades por beneficiaria
    @GetMapping("/distribucion")
    public ResponseEntity<List<DistribucionDTO>> distribucion(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<DistribucionDTO> lista = tS.distribucionPorActividad(inicio, fin)
                .stream()
                .map(item -> {
                    DistribucionDTO dto = new DistribucionDTO();
                    dto.setApodo((String) item[0]);
                    dto.setActividad((String) item[1]);
                    dto.setCantidad(((Number) item[2]).longValue());
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-148 / HU-065 / HU-102: productos que necesitan reposición
    @GetMapping("/reposicion")
    public ResponseEntity<List<ReposicionDTO>> reposicion() {
        List<ReposicionDTO> lista = pS.listarParaReposicion()
                .stream()
                .map(item -> {
                    ReposicionDTO dto = new ReposicionDTO();
                    dto.setIdProducto(((Number) item[0]).longValue());
                    dto.setProducto((String) item[1]);
                    dto.setUnidad((String) item[2]);
                    dto.setStockEstimado((BigDecimal) item[3]);
                    dto.setStockMinimo((BigDecimal) item[4]);
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-149 / HU-102: productos de mayor consumo
    @GetMapping("/mayor-consumo")
    public ResponseEntity<List<CantidadProductoDTO>> mayorConsumo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<CantidadProductoDTO> lista = miS.mayorConsumo(inicio, fin)
                .stream()
                .map(item -> {
                    CantidadProductoDTO dto = new CantidadProductoDTO();
                    dto.setProducto((String) item[0]);
                    dto.setUnidad((String) item[1]);
                    dto.setCantidad((BigDecimal) item[2]);
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-150 / HU-103: gastos por categoría (solo ADMIN, como el módulo de gastos)
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/gastos-por-categoria")
    public ResponseEntity<List<MontoDTO>> gastosPorCategoria(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<MontoDTO> lista = gS.gastosPorCategoria(inicio, fin)
                .stream()
                .map(item -> {
                    MontoDTO dto = new MontoDTO();
                    dto.setNombre((String) item[0]);
                    dto.setMonto((BigDecimal) item[1]);
                    dto.setRegistros(((Number) item[2]).longValue());
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

    // RF-151 / HU-090 / HU-104: gastos mes a mes, para comparar períodos
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/gastos-por-mes")
    public ResponseEntity<List<MontoDTO>> gastosPorMes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<MontoDTO> lista = gS.gastosPorMes(inicio, fin)
                .stream()
                .map(item -> {
                    MontoDTO dto = new MontoDTO();
                    dto.setNombre((String) item[0]);
                    dto.setMonto((BigDecimal) item[1]);
                    dto.setRegistros(((Number) item[2]).longValue());
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

    // RF-152 / HU-105: rendiciones pendientes o con diferencias
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/rendiciones-pendientes")
    public ResponseEntity<List<RendicionPendienteDTO>> rendicionesPendientes() {
        List<RendicionPendienteDTO> lista = rcS.listarPendientesODiferencias()
                .stream()
                .map(item -> {
                    RendicionPendienteDTO dto = new RendicionPendienteDTO();
                    dto.setIdRendicion(((Number) item[0]).longValue());
                    dto.setIdLista(((Number) item[1]).longValue());
                    dto.setResponsable((String) item[2]);
                    dto.setTotalRecibido((BigDecimal) item[3]);
                    dto.setTotalGastado((BigDecimal) item[4]);
                    dto.setSaldo((BigDecimal) item[5]);
                    dto.setMontoDevuelto((BigDecimal) item[6]);
                    dto.setEstado((String) item[7]);
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-153 / HU-106: egresos de los próximos días (30 por defecto)
    @GetMapping("/proximos-egresos")
    public ResponseEntity<List<EgresoProximoDTO>> proximosEgresos(@RequestParam(defaultValue = "30") int dias) {
        List<EgresoProximoDTO> lista = uS.proximosEgresos(LocalDate.now().plusDays(dias))
                .stream()
                .map(item -> {
                    EgresoProximoDTO dto = new EgresoProximoDTO();
                    dto.setIdUsuario(((Number) item[0]).longValue());
                    dto.setApodo((String) item[1]);
                    dto.setFechaEgreso((LocalDate) item[2]);
                    dto.setTurnosPendientes(((Number) item[3]).longValue());
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-142 / HU-097: ingresos y egresos de un período
    @GetMapping("/ingresos-egresos")
    public ResponseEntity<List<MovimientoResidenteDTO>> ingresosEgresos(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<MovimientoResidenteDTO> lista = uS.ingresosYEgresos(inicio, fin)
                .stream()
                .map(item -> {
                    MovimientoResidenteDTO dto = new MovimientoResidenteDTO();
                    dto.setApodo((String) item[0]);
                    dto.setTipo((String) item[1]);
                    dto.setFecha((LocalDate) item[2]);
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }

    // RF-154: estado general de actividades pendientes
    @GetMapping("/pendientes")
    public ResponseEntity<List<PendientesActividadDTO>> pendientes() {
        List<PendientesActividadDTO> lista = tS.pendientesPorActividad()
                .stream()
                .map(item -> {
                    PendientesActividadDTO dto = new PendientesActividadDTO();
                    dto.setActividad((String) item[0]);
                    dto.setPendientes(((Number) item[1]).longValue());
                    dto.setVencidos(((Number) item[2]).longValue());
                    return dto;
                }).toList();
        return ResponseEntity.ok(lista);
    }
}
