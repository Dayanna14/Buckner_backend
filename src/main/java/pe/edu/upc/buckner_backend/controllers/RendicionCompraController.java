package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;

import pe.edu.upc.buckner_backend.entities.EntregaDinero;

import pe.edu.upc.buckner_backend.entities.Comprobante;

import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaDineroService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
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
    private final ModelMapper modelMapper;
    private final IEntregaDineroService edS;
    private final IComprobanteService cS;
    private final IRendicionCompraService rcS;
    private final IListaCompraService lcS;
    private final IUsersService uS;

    public RendicionCompraController(IRendicionCompraService rcS, IListaCompraService lcS, IUsersService uS, IComprobanteService cS, IEntregaDineroService edS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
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

        RendicionCompra x = modelMapper.map(dto, RendicionCompra.class);
        x.setIdRendicion(null); // el front envía id 0 al registrar
        x.setLista(lista);
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setRevisadoPor(revisadoPor);
        x.setDevolucionConfirmadaPor(devolucionConfirmadaPor);
        if (x.getEstado() == null) {
            x.setEstado("PENDIENTE");
        }
        x.setSaldoCalculado(x.getTotalRecibido().subtract(x.getTotalGastado()));
        // Los importes de la rendición deben coincidir con lo registrado en la lista de compra
        BigDecimal entregado = edS.sumarPorLista(x.getLista().getIdLista());
        if (entregado.compareTo(x.getTotalRecibido()) != 0) {
            throw new BusinessException("El total recibido (S/ " + x.getTotalRecibido()
                    + ") no coincide con el dinero entregado para la lista (S/ " + entregado + ").");
        }
        BigDecimal gastado = cS.sumarPorLista(x.getLista().getIdLista());
        if (gastado.compareTo(x.getTotalGastado()) != 0) {
            throw new BusinessException("El total gastado (S/ " + x.getTotalGastado()
                    + ") no coincide con la suma de los comprobantes (S/ " + gastado + ").");
        }
        if (x.getMontoDevuelto() != null && x.getMontoDevuelto().compareTo(x.getTotalRecibido()) > 0) {
            throw new BusinessException("La devolución no puede ser mayor que el dinero recibido (S/ " + x.getTotalRecibido() + ").");
        }
        if ("APROBADA".equals(x.getEstado()) && cS.existenSinConfirmar(x.getLista().getIdLista())) {
            throw new BusinessException("No se puede aprobar: hay comprobantes pendientes de confirmación.");
        }
        if (x.getMontoDevuelto() != null && x.getSaldoCalculado().signum() >= 0 && x.getMontoDevuelto().compareTo(x.getSaldoCalculado()) > 0) {
            throw new BusinessException("El monto devuelto no puede ser mayor que el saldo (S/ " + x.getSaldoCalculado() + ").");
        }
        if ("APROBADA".equals(x.getEstado()) && x.getSaldoCalculado().signum() > 0
                && (x.getMontoDevuelto() == null || x.getMontoDevuelto().compareTo(x.getSaldoCalculado()) != 0)) {
            throw new BusinessException("No se puede aprobar: falta devolver el saldo de S/ " + x.getSaldoCalculado() + ".");
        }

        rcS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdRendicion())
                .toUri();

        RendicionCompraDTO responseDTO = modelMapper.map(x, RendicionCompraDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<RendicionCompraDTO>> listar() {
        List<RendicionCompraDTO> lista = rcS.list()
                .stream()
                .map(rendicionCompra -> modelMapper.map(rendicionCompra, RendicionCompraDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<RendicionCompraDTO> buscarId(@PathVariable Long id) {
        RendicionCompra x = rcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La rendición de compra no existe."));
        RendicionCompraDTO responseDTO = modelMapper.map(x, RendicionCompraDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<RendicionCompraDTO>> listarPorEstado(@PathVariable String estado) {
        List<RendicionCompraDTO> lista = rcS.listarPorEstado(estado)
                .stream()
                .map(rendicionCompra -> modelMapper.map(rendicionCompra, RendicionCompraDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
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
        // Los importes de la rendición deben coincidir con lo registrado en la lista de compra
        BigDecimal entregado = edS.sumarPorLista(existente.getLista().getIdLista());
        if (entregado.compareTo(existente.getTotalRecibido()) != 0) {
            throw new BusinessException("El total recibido (S/ " + existente.getTotalRecibido()
                    + ") no coincide con el dinero entregado para la lista (S/ " + entregado + ").");
        }
        BigDecimal gastado = cS.sumarPorLista(existente.getLista().getIdLista());
        if (gastado.compareTo(existente.getTotalGastado()) != 0) {
            throw new BusinessException("El total gastado (S/ " + existente.getTotalGastado()
                    + ") no coincide con la suma de los comprobantes (S/ " + gastado + ").");
        }
        if (existente.getMontoDevuelto() != null && existente.getMontoDevuelto().compareTo(existente.getTotalRecibido()) > 0) {
            throw new BusinessException("La devolución no puede ser mayor que el dinero recibido (S/ " + existente.getTotalRecibido() + ").");
        }
        if ("APROBADA".equals(existente.getEstado()) && cS.existenSinConfirmar(existente.getLista().getIdLista())) {
            throw new BusinessException("No se puede aprobar: hay comprobantes pendientes de confirmación.");
        }
        if (existente.getMontoDevuelto() != null && existente.getSaldoCalculado().signum() >= 0 && existente.getMontoDevuelto().compareTo(existente.getSaldoCalculado()) > 0) {
            throw new BusinessException("El monto devuelto no puede ser mayor que el saldo (S/ " + existente.getSaldoCalculado() + ").");
        }
        if ("APROBADA".equals(existente.getEstado()) && existente.getSaldoCalculado().signum() > 0
                && (existente.getMontoDevuelto() == null || existente.getMontoDevuelto().compareTo(existente.getSaldoCalculado()) != 0)) {
            throw new BusinessException("No se puede aprobar: falta devolver el saldo de S/ " + existente.getSaldoCalculado() + ".");
        }

        rcS.update(existente);
        RendicionCompraDTO responseDTO = modelMapper.map(existente, RendicionCompraDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        RendicionCompra x = rcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La rendición de compra no existe."));
        rcS.delete(x.getIdRendicion());
        return ResponseEntity.noContent().build();
    }

}
