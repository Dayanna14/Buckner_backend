package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;

import pe.edu.upc.buckner_backend.entities.EntregaDinero;

import pe.edu.upc.buckner_backend.entities.Comprobante;

import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaDineroService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.RendicionCompraDTO;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.RendicionCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRendicionCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/rendiciones-compra")
public class RendicionCompraController {
    private final IEntregaDineroService edS;
    private final IComprobanteService cS;
    private final IRendicionCompraService rcS;
    private final IListaCompraService lcS;
    private final IUsersService uS;

    public RendicionCompraController(IRendicionCompraService rcS, IListaCompraService lcS, IUsersService uS, IComprobanteService cS, IEntregaDineroService edS) {
        this.edS = edS;
        this.cS = cS;
        this.rcS = rcS;
        this.lcS = lcS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<RendicionCompraDTO> registrar(@Valid @RequestBody RendicionCompraDTO dto) {
        ListaCompra lista = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra con id " + dto.getIdLista() + " no existe."));

        if (rcS.existePorLista(lista.getIdLista())) {
            throw new BusinessException("La lista de compra " + lista.getIdLista() + " ya tiene una rendición. Edítala en lugar de crear otra.");
        }

        Users revisadoPor = null;
        if (dto.getIdRevisadoPor() != null) {
            revisadoPor = uS.listId(dto.getIdRevisadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRevisadoPor() + " no existe."));
        }

        Users devolucionConfirmadaPor = null;
        if (dto.getIdDevolucionConfirmadaPor() != null) {
            devolucionConfirmadaPor = uS.listId(dto.getIdDevolucionConfirmadaPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdDevolucionConfirmadaPor() + " no existe."));
        }

        RendicionCompra x = new RendicionCompra();
        x.setLista(lista);
        x.setTotalRecibido(dto.getTotalRecibido());
        x.setTotalGastado(dto.getTotalGastado());
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setRevisadoPor(revisadoPor);
        x.setFechaRevision(dto.getFechaRevision());
        x.setMontoDevuelto(dto.getMontoDevuelto());
        x.setDevolucionConfirmadaPor(devolucionConfirmadaPor);
        if (x.getEstado() == null) {
            x.setEstado("PENDIENTE");
        }
        x.setSaldoCalculado(x.getTotalRecibido().subtract(x.getTotalGastado()));
        validarCuadre(x);

        rcS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdRendicion())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<RendicionCompraDTO>> listar() {
        return ResponseEntity.ok(rcS.list().stream().map(this::mapToDTO).toList());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<RendicionCompraDTO> buscarId(@PathVariable Long id) {
        RendicionCompra x = rcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La rendición de compra no existe."));
        return ResponseEntity.ok(mapToDTO(x));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<RendicionCompraDTO>> listarPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(rcS.listarPorEstado(estado).stream().map(this::mapToDTO).toList());
    }

    @PutMapping
    public ResponseEntity<RendicionCompraDTO> actualizar(@Valid @RequestBody RendicionCompraDTO dto) {
        RendicionCompra existente = rcS.listId(dto.getIdRendicion())
                .orElseThrow(() -> new ResourceNotFoundException("La rendición de compra con id " + dto.getIdRendicion() + " no existe."));

        ListaCompra lista = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra con id " + dto.getIdLista() + " no existe."));

        Users revisadoPor = null;
        if (dto.getIdRevisadoPor() != null) {
            revisadoPor = uS.listId(dto.getIdRevisadoPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRevisadoPor() + " no existe."));
        }

        Users devolucionConfirmadaPor = null;
        if (dto.getIdDevolucionConfirmadaPor() != null) {
            devolucionConfirmadaPor = uS.listId(dto.getIdDevolucionConfirmadaPor())
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdDevolucionConfirmadaPor() + " no existe."));
        }

        existente.setLista(lista);
        existente.setTotalRecibido(dto.getTotalRecibido());
        existente.setTotalGastado(dto.getTotalGastado());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setRevisadoPor(revisadoPor);
        existente.setFechaRevision(dto.getFechaRevision());
        existente.setMontoDevuelto(dto.getMontoDevuelto());
        existente.setDevolucionConfirmadaPor(devolucionConfirmadaPor);
        if (existente.getEstado() == null) {
            existente.setEstado("PENDIENTE");
        }
        existente.setSaldoCalculado(existente.getTotalRecibido().subtract(existente.getTotalGastado()));
        validarCuadre(existente);

        rcS.update(existente);
        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        RendicionCompra x = rcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La rendición de compra no existe."));
        rcS.delete(x.getIdRendicion());
        return ResponseEntity.noContent().build();
    }

    // Los importes de la rendición deben coincidir con lo registrado en la lista de compra
    private void validarCuadre(RendicionCompra r) {
        Long idLista = r.getLista().getIdLista();

        // Si no hay entregas o comprobantes, la suma es 0 y los montos declarados deben ser 0
        List<EntregaDinero> entregas = edS.listarPorLista(idLista);
        BigDecimal entregado = entregas.stream().map(EntregaDinero::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (entregado.compareTo(r.getTotalRecibido()) != 0) {
            throw new BusinessException("El total recibido (S/ " + r.getTotalRecibido()
                    + ") no coincide con el dinero entregado para la lista (S/ " + entregado + ").");
        }

        List<Comprobante> comprobantes = cS.listarPorLista(idLista);
        BigDecimal gastado = comprobantes.stream().map(Comprobante::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (gastado.compareTo(r.getTotalGastado()) != 0) {
            throw new BusinessException("El total gastado (S/ " + r.getTotalGastado()
                    + ") no coincide con la suma de los comprobantes (S/ " + gastado + ").");
        }

        BigDecimal saldo = r.getSaldoCalculado();
        if (r.getMontoDevuelto() != null && r.getMontoDevuelto().compareTo(r.getTotalRecibido()) > 0) {
            throw new BusinessException("La devolución no puede ser mayor que el dinero recibido (S/ " + r.getTotalRecibido() + ").");
        }
        if ("APROBADA".equals(r.getEstado()) && comprobantes.stream().anyMatch(c -> c.getConfirmadoPor() == null)) {
            throw new BusinessException("No se puede aprobar: hay comprobantes pendientes de confirmación.");
        }
        if (r.getMontoDevuelto() != null && saldo.signum() >= 0 && r.getMontoDevuelto().compareTo(saldo) > 0) {
            throw new BusinessException("El monto devuelto no puede ser mayor que el saldo (S/ " + saldo + ").");
        }
        if ("APROBADA".equals(r.getEstado()) && saldo.signum() > 0
                && (r.getMontoDevuelto() == null || r.getMontoDevuelto().compareTo(saldo) != 0)) {
            throw new BusinessException("No se puede aprobar: falta devolver el saldo de S/ " + saldo + ".");
        }
    }

    private RendicionCompraDTO mapToDTO(RendicionCompra x) {
        RendicionCompraDTO dto = new RendicionCompraDTO();
        dto.setIdRendicion(x.getIdRendicion());
        dto.setIdLista(x.getLista().getIdLista());
        dto.setTotalRecibido(x.getTotalRecibido());
        dto.setTotalGastado(x.getTotalGastado());
        dto.setSaldoCalculado(x.getSaldoCalculado());
        dto.setEstado(x.getEstado());
        if (x.getRevisadoPor() != null) {
            dto.setIdRevisadoPor(x.getRevisadoPor().getId());
            dto.setApodoRevisadoPor(x.getRevisadoPor().getApodo());
        }
        dto.setFechaRevision(x.getFechaRevision());
        dto.setMontoDevuelto(x.getMontoDevuelto());
        if (x.getDevolucionConfirmadaPor() != null) {
            dto.setIdDevolucionConfirmadaPor(x.getDevolucionConfirmadaPor().getId());
            dto.setApodoDevolucionConfirmadaPor(x.getDevolucionConfirmadaPor().getApodo());
        }
        return dto;
    }
}
