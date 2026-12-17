package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ListaCompraDTO;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IUsersRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/listas-compra")
public class ListaCompraController {
    private final IListaCompraService lcS;
    private final IUsersRepository uR;

    public ListaCompraController(IListaCompraService lcS, IUsersRepository uR) {
        this.lcS = lcS;
        this.uR = uR;
    }

    @PostMapping
    public ResponseEntity<ListaCompraDTO> registrar(@Valid @RequestBody ListaCompraDTO dto) {
        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        ListaCompra lc = new ListaCompra();
        lc.setFecha(dto.getFecha());
        lc.setTipo(dto.getTipo());
        lc.setCerrada(dto.getCerrada());
        lc.setUsuario(usuario);

        lcS.insert(lc);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(lc.getIdLista())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(lc));
    }

    @GetMapping
    public ResponseEntity<List<ListaCompraDTO>> listar() {
        List<ListaCompraDTO> lista = lcS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListaCompraDTO> buscarId(@PathVariable Long id) {
        ListaCompra lc = lcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la lista de compra con el id: " + id));
        return ResponseEntity.ok(mapToDTO(lc));
    }

    @GetMapping("/estado")
    public ResponseEntity<List<ListaCompraDTO>> listarPorEstado(@RequestParam Boolean cerrada) {
        List<ListaCompraDTO> lista = lcS.listarPorEstado(cerrada)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ListaCompraDTO> actualizar(@Valid @RequestBody ListaCompraDTO dto) {
        ListaCompra existente = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una lista de compra con el id: " + dto.getIdLista()));

        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        existente.setFecha(dto.getFecha());
        existente.setTipo(dto.getTipo());
        existente.setCerrada(dto.getCerrada());
        existente.setUsuario(usuario);

        lcS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ListaCompra existente = lcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra no existe!!."));
        lcS.delete(existente.getIdLista());
        return ResponseEntity.noContent().build();
    }

    private ListaCompraDTO mapToDTO(ListaCompra lc) {
        ListaCompraDTO dto = new ListaCompraDTO();
        dto.setIdLista(lc.getIdLista());
        dto.setFecha(lc.getFecha());
        dto.setTipo(lc.getTipo());
        dto.setCerrada(lc.getCerrada());
        dto.setIdUsuario(lc.getUsuario().getId());
        dto.setApodoUsuario(lc.getUsuario().getApodo());
        return dto;
    }
}
