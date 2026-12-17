package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.IngredientePlatoDTO;
import pe.edu.upc.buckner_backend.entities.IngredientePlato;
import pe.edu.upc.buckner_backend.entities.Plato;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IIngredientePlatoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("/api/ingredientes-plato")
public class IngredientePlatoController {
    private final IIngredientePlatoService ipS;
    private final IPlatoService plS;
    private final IProductoService pS;
    private final ModelMapper modelMapper;

    public IngredientePlatoController(IIngredientePlatoService ipS, IPlatoService plS, IProductoService pS, ModelMapper modelMapper) {
        this.ipS = ipS;
        this.plS = plS;
        this.pS = pS;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<IngredientePlatoDTO> registrar(@Valid @RequestBody IngredientePlatoDTO dto) {
        Plato plato = plS.listId(dto.getIdPlato())
                .orElseThrow(() -> new ResourceNotFoundException("El plato no existe!!."));
        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto no existe!!."));

        IngredientePlato ip = new IngredientePlato();
        ip.setCantidadPorPersona(dto.getCantidadPorPersona());
        ip.setPlato(plato);
        ip.setProducto(producto);

        ipS.insert(ip);

        IngredientePlatoDTO responseDTO = mapToDTO(ip);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(ip.getIdIngrediente())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<IngredientePlatoDTO>> listar() {
        List<IngredientePlatoDTO> lista = ipS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/plato/{idPlato}")
    public ResponseEntity<List<IngredientePlatoDTO>> listarPorPlato(@PathVariable Long idPlato) {
        List<IngredientePlatoDTO> lista = ipS.listarPorPlato(idPlato)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<IngredientePlatoDTO> actualizar(@Valid @RequestBody IngredientePlatoDTO dto) {
        IngredientePlato existente = ipS.listId(dto.getIdIngrediente())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un ingrediente con el id: " + dto.getIdIngrediente()));

        Plato plato = plS.listId(dto.getIdPlato())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un plato con el id: " + dto.getIdPlato()));

        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un producto con el id: " + dto.getIdProducto()));

        existente.setCantidadPorPersona(dto.getCantidadPorPersona());
        existente.setPlato(plato);
        existente.setProducto(producto);

        ipS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        IngredientePlato existente = ipS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El ingrediente no existe!!."));
        ipS.delete(existente.getIdIngrediente());
        return ResponseEntity.noContent().build();
    }

    private IngredientePlatoDTO mapToDTO(IngredientePlato ip) {
        IngredientePlatoDTO dto = new IngredientePlatoDTO();
        dto.setIdIngrediente(ip.getIdIngrediente());
        dto.setCantidadPorPersona(ip.getCantidadPorPersona());
        dto.setIdPlato(ip.getPlato().getIdPlato());
        dto.setIdProducto(ip.getProducto().getIdProducto());
        dto.setNombreProducto(ip.getProducto().getNombre());
        dto.setUnidadProducto(ip.getProducto().getUnidad());
        return dto;
    }
}
