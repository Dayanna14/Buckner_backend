package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ItemListaCompraDTO;

import pe.edu.upc.buckner_backend.entities.ItemListaCompra;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/items-lista")
public class ItemListaCompraController {
    private final IItemListaCompraService ilcS;
    private final IListaCompraService lcS;
    private final IProductoService pS;

    public ItemListaCompraController(IItemListaCompraService ilcS, IListaCompraService lcS, IProductoService pS) {
        this.ilcS = ilcS;
        this.lcS = lcS;
        this.pS = pS;
    }

    @PostMapping
    public ResponseEntity<ItemListaCompraDTO> registrar(@Valid @RequestBody ItemListaCompraDTO dto) {
        if (ilcS.existeProductoEnLista(dto.getIdLista(), dto.getIdProducto(), null)) {
            throw new BusinessException("Ese producto ya está en la lista. Modifica la cantidad en lugar de agregarlo otra vez.");
        }
        ListaCompra lc = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("La lista de compra no existe!!."));
        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto no existe!!."));

        validarListaAbierta(lc);
        ItemListaCompra item = new ItemListaCompra();
        item.setCantidad(dto.getCantidad());
        item.setPrecioUnitario(dto.getPrecioUnitario());
        item.setEstado(dto.getEstado());
        item.setListaCompra(lc);
        item.setProducto(producto);

        ilcS.insert(item);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(item.getIdItem())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(item));
    }

    @GetMapping
    public ResponseEntity<List<ItemListaCompraDTO>> listar() {
        List<ItemListaCompraDTO> lista = ilcS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/lista/{idLista}")
    public ResponseEntity<List<ItemListaCompraDTO>> listarPorLista(@PathVariable Long idLista) {
        List<ItemListaCompraDTO> lista = ilcS.listarPorLista(idLista)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ItemListaCompraDTO> actualizar(@Valid @RequestBody ItemListaCompraDTO dto) {
        if (ilcS.existeProductoEnLista(dto.getIdLista(), dto.getIdProducto(), dto.getIdItem())) {
            throw new BusinessException("Ese producto ya está en la lista.");
        }
        ItemListaCompra existente = ilcS.listId(dto.getIdItem())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un item con el id: " + dto.getIdItem()));

        ListaCompra lc = lcS.listId(dto.getIdLista())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una lista de compra con el id: " + dto.getIdLista()));

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un producto con el id: " + dto.getIdProducto()));

        validarListaAbierta(existente.getListaCompra());
        existente.setCantidad(dto.getCantidad());
        existente.setPrecioUnitario(dto.getPrecioUnitario());
        existente.setEstado(dto.getEstado());
        existente.setListaCompra(lc);
        existente.setProducto(producto);

        validarListaAbierta(lc);
        ilcS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ItemListaCompra existente = ilcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El item no existe!!."));
        validarListaAbierta(existente.getListaCompra());
        ilcS.delete(existente.getIdItem());
        return ResponseEntity.noContent().build();
    }

    private ItemListaCompraDTO mapToDTO(ItemListaCompra item) {
        ItemListaCompraDTO dto = new ItemListaCompraDTO();
        dto.setIdItem(item.getIdItem());
        dto.setCantidad(item.getCantidad());
        dto.setPrecioUnitario(item.getPrecioUnitario());
        dto.setEstado(item.getEstado());
        dto.setIdLista(item.getListaCompra().getIdLista());
        dto.setIdProducto(item.getProducto().getIdProducto());
        dto.setNombreProducto(item.getProducto().getNombre());
        dto.setUnidadProducto(item.getProducto().getUnidad());
        return dto;
    }

    // Una lista cerrada ya no acepta productos nuevos ni cambios de cantidad o precio
    private void validarListaAbierta(ListaCompra lista) {
        if (Boolean.TRUE.equals(lista.getCerrada())) {
            throw new BusinessException("La lista de compra " + lista.getIdLista() + " está cerrada y no se puede modificar.");
        }
    }
}
