package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPeriodoDelegadaService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.AprobacionReporteDTO;
import pe.edu.upc.buckner_backend.entities.AprobacionReporte;
import pe.edu.upc.buckner_backend.entities.ReporteMensual;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IAprobacionReporteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/aprobaciones-reporte")
public class AprobacionReporteController {
    private final IGastoService gS;
    private final IPeriodoDelegadaService pdS;
    private final IAprobacionReporteService arS;
    private final IReporteMensualService rmS;
    private final IUsersService uS;

    public AprobacionReporteController(IAprobacionReporteService arS, IReporteMensualService rmS, IUsersService uS, IPeriodoDelegadaService pdS, IGastoService gS) {
        this.gS = gS;
        this.pdS = pdS;
        this.arS = arS;
        this.rmS = rmS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<AprobacionReporteDTO> registrar(@Valid @RequestBody AprobacionReporteDTO dto) {
        ReporteMensual reporte = rmS.listId(dto.getIdReporte())
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual con id " + dto.getIdReporte() + " no existe."));

        Users aprobadoPor = uS.listId(dto.getIdAprobadoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAprobadoPor() + " no existe."));

        AprobacionReporte x = new AprobacionReporte();
        x.setReporte(reporte);
        x.setAprobadoPor(aprobadoPor);
        x.setFecha(dto.getFecha());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setObservacion(dto.getObservacion());
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        validarDelegadaEnPeriodo(aprobadoPor);
        if (!"APROBADO".equals(x.getEstado()) && !"OBSERVADO".equals(x.getEstado())) {
            throw new BusinessException("El estado de la aprobación debe ser APROBADO u OBSERVADO.");
        }
        if ("APROBADO".equals(x.getEstado())) {
            java.time.LocalDate inicio = java.time.LocalDate.parse(reporte.getMes() + "-01");
            java.time.LocalDate fin = inicio.withDayOfMonth(inicio.lengthOfMonth());
            // Un gasto está pendiente de revisión si su comprobante todavía no fue confirmado
            boolean pendientes = gS.listarPorRango(inicio, fin).stream().anyMatch(g ->
                    !"ANULADO".equals(g.getEstado()) && g.getComprobante() != null && g.getComprobante().getConfirmadoPor() == null);
            if (pendientes) {
                throw new BusinessException("No se puede aprobar: hay gastos de " + reporte.getMes() + " con comprobantes sin confirmar.");
            }
            // Un gasto sin comprobante necesita una justificación autorizada
            boolean sinSustento = gS.listarPorRango(inicio, fin).stream().anyMatch(g ->
                    !"ANULADO".equals(g.getEstado()) && g.getComprobante() == null && g.getJustificacionAutorizadaPor() == null);
            if (sinSustento) {
                throw new BusinessException("No se puede aprobar: hay gastos de " + reporte.getMes()
                        + " sin comprobante ni justificación autorizada.");
            }
        }
        arS.insert(x);

        // APROBADO deja el reporte aprobado; OBSERVADO lo regresa a BORRADOR para corregirlo
        reporte.setEstado("APROBADO".equals(x.getEstado()) ? "APROBADO" : "BORRADOR");
        rmS.update(reporte);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdAprobacionReporte())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<AprobacionReporteDTO>> listar() {
        return ResponseEntity.ok(arS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AprobacionReporteDTO> buscarId(@PathVariable Long id) {
        AprobacionReporte x = arS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del reporte no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/reporte/{idReporte}")
    public ResponseEntity<List<AprobacionReporteDTO>> listarPorReporte(@PathVariable Long idReporte) {
        return ResponseEntity.ok(arS.listarPorReporte(idReporte).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<AprobacionReporteDTO> actualizar(@Valid @RequestBody AprobacionReporteDTO dto) {
        AprobacionReporte existente = arS.listId(dto.getIdAprobacionReporte())
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del reporte con id " + dto.getIdAprobacionReporte() + " no existe."));

        ReporteMensual reporte = rmS.listId(dto.getIdReporte())
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual con id " + dto.getIdReporte() + " no existe."));

        Users aprobadoPor = uS.listId(dto.getIdAprobadoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdAprobadoPor() + " no existe."));

        existente.setReporte(reporte);
        existente.setAprobadoPor(aprobadoPor);
        existente.setFecha(dto.getFecha());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setObservacion(dto.getObservacion());
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        validarDelegadaEnPeriodo(aprobadoPor);
        arS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        AprobacionReporte x = arS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La aprobación del reporte no existe."));
        arS.delete(x.getIdAprobacionReporte());
        return ResponseEntity.noContent().build();
    }

    private AprobacionReporteDTO mapToDTO(AprobacionReporte x) {
        AprobacionReporteDTO dto = new AprobacionReporteDTO();
        dto.setIdAprobacionReporte(x.getIdAprobacionReporte());
        dto.setIdReporte(x.getReporte().getIdReporte());
        dto.setIdAprobadoPor(x.getAprobadoPor().getId());
        dto.setApodoAprobadoPor(x.getAprobadoPor().getApodo());
        dto.setFecha(x.getFecha());
        dto.setEstado(x.getEstado());
        dto.setObservacion(x.getObservacion());
        return dto;
    }

    // Si quien aprueba es DELEGADA (y no ADMIN), debe tener un período ACTIVA que incluya hoy
    private void validarDelegadaEnPeriodo(Users u) {
        if (u == null) {
            return;
        }
        List<String> roles = u.getRoles().stream().map(r -> r.getRol().toUpperCase()).toList();
        if (roles.contains("ADMIN") || !roles.contains("DELEGADA")) {
            return;
        }
        java.time.LocalDate hoy = java.time.LocalDate.now();
        boolean vigente = pdS.listarPorUsuario(u.getId()).stream().anyMatch(p ->
                "ACTIVA".equals(p.getEstado()) && !hoy.isBefore(p.getFechaInicio()) && !hoy.isAfter(p.getFechaFin()));
        if (!vigente) {
            throw new BusinessException(u.getApodo() + " no está dentro de su período de delegada y no puede aprobar.");
        }
    }
}
