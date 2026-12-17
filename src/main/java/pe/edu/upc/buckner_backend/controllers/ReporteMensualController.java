package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ReporteMensualDTO;
import pe.edu.upc.buckner_backend.entities.ReporteMensual;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/reportes-mensuales")
public class ReporteMensualController {
    private final IGastoService gS;
    private final IReporteMensualService rmS;
    private final IUsersService uS;

    public ReporteMensualController(IReporteMensualService rmS, IUsersService uS, IGastoService gS) {
        this.gS = gS;
        this.rmS = rmS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<ReporteMensualDTO> registrar(@Valid @RequestBody ReporteMensualDTO dto) {
        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        ReporteMensual x = new ReporteMensual();
        x.setMes(dto.getMes());
        x.setVersion(dto.getVersion());
        x.setTotalGastos(dto.getTotalGastos());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setGeneradoPor(generadoPor);
        x.setFechaGeneracion(dto.getFechaGeneracion());
        if (x.getEstado() == null) {
            x.setEstado("BORRADOR");
        }
        if (x.getVersion() == null) {
            x.setVersion(1);
        }
        if (x.getFechaGeneracion() == null) {
            x.setFechaGeneracion(LocalDateTime.now());
        }

        if ("APROBADO".equals(x.getEstado())) {
            throw new BusinessException("El reporte se aprueba en /api/aprobaciones-reporte.");
        }
        x.setTotalGastos(calcularTotal(x.getMes()));
        rmS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdReporte())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<ReporteMensualDTO>> listar() {
        return ResponseEntity.ok(rmS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReporteMensualDTO> buscarId(@PathVariable Long id) {
        ReporteMensual x = rmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/mes/{mes}")
    public ResponseEntity<List<ReporteMensualDTO>> listarPorMes(@PathVariable String mes) {
        return ResponseEntity.ok(rmS.listarPorMes(mes).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<ReporteMensualDTO> actualizar(@Valid @RequestBody ReporteMensualDTO dto) {
        ReporteMensual existente = rmS.listId(dto.getIdReporte())
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual con id " + dto.getIdReporte() + " no existe."));

        if ("APROBADO".equals(existente.getEstado())) {
            throw new BusinessException("El reporte está APROBADO y no se puede modificar directamente.");
        }
        if ("APROBADO".equalsIgnoreCase(dto.getEstado())) {
            throw new BusinessException("El reporte se aprueba en /api/aprobaciones-reporte.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        existente.setMes(dto.getMes());
        existente.setVersion(dto.getVersion());
        existente.setTotalGastos(dto.getTotalGastos());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setGeneradoPor(generadoPor);
        existente.setFechaGeneracion(dto.getFechaGeneracion());
        if (existente.getEstado() == null) {
            existente.setEstado("BORRADOR");
        }
        if (existente.getVersion() == null) {
            existente.setVersion(1);
        }
        if (existente.getFechaGeneracion() == null) {
            existente.setFechaGeneracion(LocalDateTime.now());
        }

        existente.setTotalGastos(calcularTotal(existente.getMes()));
        rmS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ReporteMensual x = rmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual no existe."));
        if ("APROBADO".equals(x.getEstado())) {
            throw new BusinessException("Un reporte APROBADO no se puede eliminar.");
        }
        rmS.delete(x.getIdReporte());
        return ResponseEntity.noContent().build();
    }

    private ReporteMensualDTO mapToDTO(ReporteMensual x) {
        ReporteMensualDTO dto = new ReporteMensualDTO();
        dto.setIdReporte(x.getIdReporte());
        dto.setMes(x.getMes());
        dto.setVersion(x.getVersion());
        dto.setTotalGastos(x.getTotalGastos());
        dto.setEstado(x.getEstado());
        dto.setIdGeneradoPor(x.getGeneradoPor().getId());
        dto.setApodoGeneradoPor(x.getGeneradoPor().getApodo());
        dto.setFechaGeneracion(x.getFechaGeneracion());
        return dto;
    }

    // El total del reporte es la suma de los gastos del mes que no están anulados
    private java.math.BigDecimal calcularTotal(String mes) {
        java.time.LocalDate inicio = java.time.LocalDate.parse(mes + "-01");
        java.time.LocalDate fin = inicio.withDayOfMonth(inicio.lengthOfMonth());
        return gS.listarPorRango(inicio, fin).stream()
                .filter(g -> !"ANULADO".equals(g.getEstado()))
                .map(g -> g.getMonto())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }
}
