package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.servicesinterfaces.ICompraProductoService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.GastoDTO;
import pe.edu.upc.buckner_backend.entities.CategoriaGasto;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.entities.Gasto;
import pe.edu.upc.buckner_backend.entities.HistorialGasto;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICategoriaGastoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialGastoService;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/gastos")
public class GastoController {
    private final ModelMapper modelMapper;
    private final IReporteMensualService rmS;
    private final IGastoService gS;
    private final ICategoriaGastoService cgS;
    private final IUsersService uS;
    private final IComprobanteService cS;
    private final IHistorialGastoService hgS;
    private final UsuariaActual usuariaActual;

    private final ICompraProductoService cpS;

    public GastoController(IGastoService gS, ICategoriaGastoService cgS, IUsersService uS, IComprobanteService cS, IReporteMensualService rmS,
                           IHistorialGastoService hgS, UsuariaActual usuariaActual, ModelMapper modelMapper, ICompraProductoService cpS) {
        this.cpS = cpS;
        this.modelMapper = modelMapper;
        this.hgS = hgS;
        this.usuariaActual = usuariaActual;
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

        Gasto x = modelMapper.map(dto, Gasto.class);
        x.setIdGasto(null); // el front envía id 0 al registrar
        x.setCategoria(categoria);
        x.setRegistradoPor(registradoPor);
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setComprobante(comprobante);
        x.setJustificacion(dto.getJustificacion());
        x.setJustificacionAutorizadaPor(null);
        if (dto.getIdJustificacionAutorizadaPor() != null) {
            if (dto.getJustificacion() == null || dto.getJustificacion().isBlank()) {
                throw new BusinessException("Para autorizar un gasto sin comprobante primero se escribe la justificación.");
            }
            Users autorizadaPor = uS.listId(dto.getIdJustificacionAutorizadaPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdJustificacionAutorizadaPor() + " no existe."));
            x.setJustificacionAutorizadaPor(autorizadaPor);
        }
        if (x.getEstado() == null) {
            x.setEstado("REGISTRADO");
        }

        if (rmS.mesAprobado(x.getFecha().toString().substring(0, 7))) {
            throw new BusinessException("El mes " + x.getFecha().toString().substring(0, 7) + " ya está cerrado. Para cambiar un gasto, primero hay que reabrirlo.");
        }
        gS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdGasto())
                .toUri();

        GastoDTO responseDTO = modelMapper.map(x, GastoDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<GastoDTO>> listar() {
        List<GastoDTO> lista = gS.list()
                .stream()
                .map(gasto -> modelMapper.map(gasto, GastoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GastoDTO> buscarId(@PathVariable Long id) {
        Gasto x = gS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El gasto no existe."));
        GastoDTO responseDTO = modelMapper.map(x, GastoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/categoria/{idCategoria}")
    public ResponseEntity<List<GastoDTO>> listarPorCategoria(@PathVariable Long idCategoria) {
        List<GastoDTO> lista = gS.listarPorCategoria(idCategoria)
                .stream()
                .map(gasto -> modelMapper.map(gasto, GastoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/rango")
    public ResponseEntity<List<GastoDTO>> listarPorRango(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
                                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<GastoDTO> lista = gS.listarPorRango(inicio, fin)
                .stream()
                .map(gasto -> modelMapper.map(gasto, GastoDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @Transactional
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

        if (rmS.mesAprobado(existente.getFecha().toString().substring(0, 7))) {
            throw new BusinessException("El mes " + existente.getFecha().toString().substring(0, 7) + " ya está cerrado. Para cambiar un gasto, primero hay que reabrirlo.");
        }
        existente.setFecha(dto.getFecha());
        existente.setConcepto(dto.getConcepto());
        existente.setMonto(dto.getMonto());
        existente.setCategoria(categoria);
        existente.setRegistradoPor(registradoPor);
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setComprobante(comprobante);
        existente.setJustificacion(dto.getJustificacion());
        existente.setJustificacionAutorizadaPor(null);
        if (dto.getIdJustificacionAutorizadaPor() != null) {
            if (dto.getJustificacion() == null || dto.getJustificacion().isBlank()) {
                throw new BusinessException("Para autorizar un gasto sin comprobante primero se escribe la justificación.");
            }
            Users autorizadaPor = uS.listId(dto.getIdJustificacionAutorizadaPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdJustificacionAutorizadaPor() + " no existe."));
            existente.setJustificacionAutorizadaPor(autorizadaPor);
        }
        if (existente.getEstado() == null) {
            existente.setEstado("REGISTRADO");
        }

        if (rmS.mesAprobado(existente.getFecha().toString().substring(0, 7))) {
            throw new BusinessException("El mes " + existente.getFecha().toString().substring(0, 7) + " ya está cerrado. Para cambiar un gasto, primero hay que reabrirlo.");
        }
        gS.update(existente);
        // El comprobante dice lo mismo que su gasto: así la rendición de la compra y el informe siempre cuadran
        if (comprobante != null) {
            comprobante.setTotal(existente.getMonto());
            comprobante.setFecha(existente.getFecha());
            cS.update(comprobante);
        }
        GastoDTO responseDTO = modelMapper.map(existente, GastoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Gasto x = gS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El gasto no existe."));
        if (rmS.mesAprobado(x.getFecha().toString().substring(0, 7))) {
            throw new BusinessException("El mes " + x.getFecha().toString().substring(0, 7) + " ya está cerrado. Para cambiar un gasto, primero hay que reabrirlo.");
        }
        if ("ANULADO".equals(x.getEstado())) {
            throw new BusinessException("El gasto ya está ANULADO.");
        }
        // Anulación con trazabilidad (RF-124, tabla 7.15): el gasto no se borra, deja de sumar en el reporte
        String estadoAnterior = x.getEstado();
        x.setEstado("ANULADO");
        gS.update(x);
        if (x.getComprobante() != null) {
            x.getComprobante().setAnulado(true); // el mismo papel se puede volver a subir bien
            cS.update(x.getComprobante());
            cpS.revertir(x.getComprobante(), usuariaActual.obtener()
                    .orElseThrow(() -> new BusinessException("No se identificó a la usuaria que anula el gasto.")));
        }

        HistorialGasto h = new HistorialGasto();
        h.setGasto(x);
        h.setAccion("ANULACION");
        h.setDetalle("Estado anterior: " + estadoAnterior + ". Monto: S/ " + x.getMonto() + ".");
        h.setUsuario(usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la usuaria que anula el gasto.")));
        h.setFecha(LocalDateTime.now());
        hgS.insert(h);
        return ResponseEntity.noContent().build();
    }


}
