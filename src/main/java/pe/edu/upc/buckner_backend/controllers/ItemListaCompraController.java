package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;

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
    private final ModelMapper modelMapper;
    private final IItemListaCompraService ilcS;
    private final IListaCompraService lcS;
    private final IProductoService pS;

    public ItemListaCompraController(IItemListaCompraService ilcS, IListaCompraService lcS, IProductoService pS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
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

        if (Boolean.TRUE.equals(lc.getCerrada())) {
            throw new BusinessException("La lista de compra " + lc.getIdLista() + " está cerrada y no se puede modificar.");
        }
        ItemListaCompra item = modelMapper.map(dto, ItemListaCompra.class);
        item.setIdItem(null); // el front envía id 0 al registrar
        item.setListaCompra(lc);
        item.setProducto(producto);

        ilcS.insert(item);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(item.getIdItem())
                .toUri();

        ItemListaCompraDTO responseDTO = modelMapper.map(item, ItemListaCompraDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ItemListaCompraDTO>> listar() {
        List<ItemListaCompraDTO> lista = ilcS.list()
                .stream()
                .map(itemListaCompra -> modelMapper.map(itemListaCompra, ItemListaCompraDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/lista/{idLista}")
    public ResponseEntity<List<ItemListaCompraDTO>> listarPorLista(@PathVariable Long idLista) {
        List<ItemListaCompraDTO> lista = ilcS.listarPorLista(idLista)
                .stream()
                .map(itemListaCompra -> modelMapper.map(itemListaCompra, ItemListaCompraDTO.class))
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

        if (Boolean.TRUE.equals(existente.getListaCompra().getCerrada())) {
            throw new BusinessException("La lista de compra " + existente.getListaCompra().getIdLista() + " está cerrada y no se puede modificar.");
        }
        existente.setCantidad(dto.getCantidad());
        existente.setPrecioUnitario(dto.getPrecioUnitario());
        existente.setEstado(dto.getEstado());
        existente.setListaCompra(lc);
        existente.setProducto(producto);

        if (Boolean.TRUE.equals(lc.getCerrada())) {
            throw new BusinessException("La lista de compra " + lc.getIdLista() + " está cerrada y no se puede modificar.");
        }
        ilcS.update(existente);

        ItemListaCompraDTO responseDTO = modelMapper.map(existente, ItemListaCompraDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Borrar no es para todas: solo quien administra
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ItemListaCompra existente = ilcS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El item no existe!!."));
        if (Boolean.TRUE.equals(existente.getListaCompra().getCerrada())) {
            throw new BusinessException("La lista de compra " + existente.getListaCompra().getIdLista() + " está cerrada y no se puede modificar.");
        }
        ilcS.delete(existente.getIdItem());
        return ResponseEntity.noContent().build();
    }


}
