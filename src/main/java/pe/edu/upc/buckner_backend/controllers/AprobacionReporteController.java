package pe.edu.upc.buckner_backend.controllers;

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
@RequestMapping("/api/aprobaciones-reporte")
public class AprobacionReporteController {
    private final IAprobacionReporteService arS;
    private final IReporteMensualService rmS;
    private final IUsersService uS;

    public AprobacionReporteController(IAprobacionReporteService arS, IReporteMensualService rmS, IUsersService uS) {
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

        arS.insert(x);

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
}
