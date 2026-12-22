package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.EntregaDineroDTO;
import pe.edu.upc.buckner_backend.entities.EntregaDinero;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaDineroService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/entregas-dinero")
public class EntregaDineroController {
    private final ModelMapper modelMapper;
    private final IEntregaDineroService edS;
    private final IListaCompraService lcS;
    private final IUsersService uS;

    public EntregaDineroController(IEntregaDineroService edS, IListaCompraService lcS, IUsersService uS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.edS = edS;
        this.lcS = lcS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<EntregaDineroDTO> registrar(@Valid @RequestBody EntregaDineroDTO dto) {
        ListaCompra lista = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra con id " + dto.getIdLista() + " no existe."));

        Users entregadoPor = uS.listId(dto.getIdEntregadoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdEntregadoPor() + " no existe."));

        Users recibidoPor = uS.listId(dto.getIdRecibidoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRecibidoPor() + " no existe."));

        EntregaDinero x = modelMapper.map(dto, EntregaDinero.class);
        x.setIdEntregaDinero(null); // el front envía id 0 al registrar
        x.setLista(lista);
        x.setEntregadoPor(entregadoPor);
        x.setRecibidoPor(recibidoPor);
        if (x.getFecha() == null) {
            x.setFecha(LocalDateTime.now());
        }

        // Evita registrar dos veces la misma entrega (misma lista, receptora, monto y día)
        if (edS.existeDuplicada(lista.getIdLista(), recibidoPor.getId(), x.getMonto(), x.getFecha().toLocalDate())) {
            throw new BusinessException("Esa entrega de dinero ya fue registrada hoy para la misma lista y receptora.");
        }
        edS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdEntregaDinero())
                .toUri();

        EntregaDineroDTO responseDTO = modelMapper.map(x, EntregaDineroDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<EntregaDineroDTO>> listar() {
        List<EntregaDineroDTO> lista = edS.list()
                .stream()
                .map(entregaDinero -> modelMapper.map(entregaDinero, EntregaDineroDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<EntregaDineroDTO> buscarId(@PathVariable Long id) {
        EntregaDinero x = edS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de dinero no existe."));
        EntregaDineroDTO responseDTO = modelMapper.map(x, EntregaDineroDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/lista/{idLista}")
    public ResponseEntity<List<EntregaDineroDTO>> listarPorLista(@PathVariable Long idLista) {
        List<EntregaDineroDTO> lista = edS.listarPorLista(idLista)
                .stream()
                .map(entregaDinero -> modelMapper.map(entregaDinero, EntregaDineroDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<EntregaDineroDTO> actualizar(@Valid @RequestBody EntregaDineroDTO dto) {
        EntregaDinero existente = edS.listId(dto.getIdEntregaDinero())
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de dinero con id " + dto.getIdEntregaDinero() + " no existe."));

        ListaCompra lista = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra con id " + dto.getIdLista() + " no existe."));

        Users entregadoPor = uS.listId(dto.getIdEntregadoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdEntregadoPor() + " no existe."));

        Users recibidoPor = uS.listId(dto.getIdRecibidoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdRecibidoPor() + " no existe."));

        existente.setLista(lista);
        existente.setMonto(dto.getMonto());
        existente.setFecha(dto.getFecha());
        existente.setEntregadoPor(entregadoPor);
        existente.setRecibidoPor(recibidoPor);
        if (existente.getFecha() == null) {
            existente.setFecha(LocalDateTime.now());
        }

        edS.update(existente);
        EntregaDineroDTO responseDTO = modelMapper.map(existente, EntregaDineroDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        EntregaDinero x = edS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La entrega de dinero no existe."));
        edS.delete(x.getIdEntregaDinero());
        return ResponseEntity.noContent().build();
    }
}
