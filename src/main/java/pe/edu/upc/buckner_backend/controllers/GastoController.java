package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.GastoDTO;
import pe.edu.upc.buckner_backend.entities.CategoriaGasto;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.entities.Gasto;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICategoriaGastoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/gastos")
public class GastoController {
    private final IReporteMensualService rmS;
    private final IGastoService gS;
    private final ICategoriaGastoService cgS;
    private final IUsersService uS;
    private final IComprobanteService cS;

    public GastoController(IGastoService gS, ICategoriaGastoService cgS, IUsersService uS, IComprobanteService cS, IReporteMensualService rmS) {
        this.rmS = rmS;
        this.gS = gS;
        this.cgS = cgS;
        this.uS = uS;
        this.cS = cS;
    }

    @PostMapping
    public ResponseEntity<GastoDTO> registrar(@Valid @RequestBody GastoDTO dto) {
        CategoriaGasto categoria = cgS.listId(dto.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto con id " + dto.getIdCategoria() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        Comprobante comprobante = null;
        if (dto.getIdComprobante() != null) {
            comprobante = cS.listId(dto.getIdComprobante())
                    .orElseThrow(() -> new ResourceNotFoundException("El comprobante con id " + dto.getIdComprobante() + " no existe."));
        }

        Gasto x = new Gasto();
        x.setFecha(dto.getFecha());
        x.setConcepto(dto.getConcepto());
        x.setMonto(dto.getMonto());
        x.setCategoria(categoria);
        x.setRegistradoPor(registradoPor);
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setComprobante(comprobante);
        asignarJustificacion(x, dto);
        if (x.getEstado() == null) {
            x.setEstado("REGISTRADO");
        }

        validarMesAbierto(x.getFecha());
        gS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdGasto())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @GetMapping
    public ResponseEntity<List<GastoDTO>> listar() {
        return ResponseEntity.ok(gS.list().stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GastoDTO> buscarId(@PathVariable Long id) {
        Gasto x = gS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El gasto no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @GetMapping("/categoria/{idCategoria}")
    public ResponseEntity<List<GastoDTO>> listarPorCategoria(@PathVariable Long idCategoria) {
        return ResponseEntity.ok(gS.listarPorCategoria(idCategoria).stream().map(this::mapToDTO).toList());
    }

    @GetMapping("/rango")
    public ResponseEntity<List<GastoDTO>> listarPorRango(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(gS.listarPorRango(inicio, fin).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<GastoDTO> actualizar(@Valid @RequestBody GastoDTO dto) {
        Gasto existente = gS.listId(dto.getIdGasto())
                .orElseThrow(() -> new ResourceNotFoundException("El gasto con id " + dto.getIdGasto() + " no existe."));

        CategoriaGasto categoria = cgS.listId(dto.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("La categoría de gasto con id " + dto.getIdCategoria() + " no existe."));

        Users registradoPor = uS.listId(dto.getIdRegistradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRegistradoPor() + " no existe."));

        Comprobante comprobante = null;
        if (dto.getIdComprobante() != null) {
            comprobante = cS.listId(dto.getIdComprobante())
                    .orElseThrow(() -> new ResourceNotFoundException("El comprobante con id " + dto.getIdComprobante() + " no existe."));
        }

        validarMesAbierto(existente.getFecha());
        existente.setFecha(dto.getFecha());
        existente.setConcepto(dto.getConcepto());
        existente.setMonto(dto.getMonto());
        existente.setCategoria(categoria);
        existente.setRegistradoPor(registradoPor);
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setComprobante(comprobante);
        asignarJustificacion(existente, dto);
        if (existente.getEstado() == null) {
            existente.setEstado("REGISTRADO");
        }

        validarMesAbierto(existente.getFecha());
        gS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Gasto x = gS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El gasto no existe."));
        validarMesAbierto(x.getFecha());
        gS.delete(x.getIdGasto());
        return ResponseEntity.noContent().build();
    }

    private GastoDTO mapToDTO(Gasto x) {
        GastoDTO dto = new GastoDTO();
        dto.setIdGasto(x.getIdGasto());
        dto.setFecha(x.getFecha());
        dto.setConcepto(x.getConcepto());
        dto.setMonto(x.getMonto());
        dto.setIdCategoria(x.getCategoria().getIdCategoria());
        dto.setIdRegistradoPor(x.getRegistradoPor().getId());
        dto.setApodoRegistradoPor(x.getRegistradoPor().getApodo());
        dto.setEstado(x.getEstado());
        if (x.getComprobante() != null) {
            dto.setIdComprobante(x.getComprobante().getIdComprobante());
        }
        dto.setJustificacion(x.getJustificacion());
        if (x.getJustificacionAutorizadaPor() != null) {
            dto.setIdJustificacionAutorizadaPor(x.getJustificacionAutorizadaPor().getId());
        }
        return dto;
    }

    // Los gastos de un mes con reporte APROBADO no se tocan: primero el reporte debe ser OBSERVADO (devuelto)
    private void validarMesAbierto(java.time.LocalDate fecha) {
        String mes = fecha.toString().substring(0, 7);
        boolean aprobado = rmS.listarPorMes(mes).stream().anyMatch(r -> "APROBADO".equals(r.getEstado()));
        if (aprobado) {
            throw new BusinessException("El reporte de " + mes + " está APROBADO. Para corregir un gasto, primero debe ser observado.");
        }
    }

    // Un gasto sin comprobante se puede registrar; para autorizar la excepción hace falta una justificación
    private void asignarJustificacion(Gasto g, GastoDTO dto) {
        g.setJustificacion(dto.getJustificacion());
        g.setJustificacionAutorizadaPor(null);
        if (dto.getIdJustificacionAutorizadaPor() != null) {
            if (dto.getJustificacion() == null || dto.getJustificacion().isBlank()) {
                throw new BusinessException("Para autorizar un gasto sin comprobante primero se escribe la justificación.");
            }
            g.setJustificacionAutorizadaPor(uS.listId(dto.getIdJustificacionAutorizadaPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdJustificacionAutorizadaPor() + " no existe.")));
        }
    }
}
