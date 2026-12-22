package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IVersionRecetaService;

import pe.edu.upc.buckner_backend.entities.VersionReceta;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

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
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/ingredientes-plato")
public class IngredientePlatoController {
    private final IPlatoMenuService pmS;
    private final IVersionRecetaService vrS;
    private final IIngredientePlatoService ipS;
    private final IPlatoService plS;
    private final IProductoService pS;
    private final ModelMapper modelMapper;

    public IngredientePlatoController(IIngredientePlatoService ipS, IPlatoService plS, IProductoService pS, ModelMapper modelMapper, IVersionRecetaService vrS, IPlatoMenuService pmS) {
        this.pmS = pmS;
        this.vrS = vrS;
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

        IngredientePlato ip = modelMapper.map(dto, IngredientePlato.class);
        ip.setIdIngrediente(null); // el front envía id 0 al registrar
        ip.setProducto(producto);
        // Usa la versión indicada o la VIGENTE del plato; si el plato aún no tiene versiones, crea la versión 1.
        VersionReceta version;
        if (dto.getIdVersion() != null) {
            version = vrS.listId(dto.getIdVersion())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe la versión de receta con el id: " + dto.getIdVersion()));
            if (!version.getPlato().getIdPlato().equals(plato.getIdPlato())) {
                throw new BusinessException("La versión de receta no pertenece a ese plato.");
            }
        } else {
            version = vrS.obtenerVigente(plato.getIdPlato()).orElse(null);
            if (version == null) {
                version = new VersionReceta();
                version.setPlato(plato);
                version.setVersion(1);
                version.setFechaInicio(java.time.LocalDate.now());
                version.setEstado("VIGENTE");
                vrS.insert(version);
            }
        }
        ip.setVersionReceta(version);
        if ("REEMPLAZADA".equals(ip.getVersionReceta().getEstado())) {
            throw new BusinessException("La versión " + ip.getVersionReceta().getVersion() + " es histórica y no se puede modificar. Crea una nueva versión de la receta.");
        }
        if (pmS.versionUsadaEnMenus(ip.getVersionReceta().getIdVersion())) {
            throw new BusinessException("La versión " + ip.getVersionReceta().getVersion() + " ya se usó en menús: sus ingredientes no se cambian. Crea una nueva versión de la receta.");
        }
        if (ipS.existeProductoEnVersion(ip.getVersionReceta().getIdVersion(), producto.getIdProducto(), null)) {
            throw new BusinessException("Ese producto ya está en esta versión de la receta.");
        }

        ipS.insert(ip);

        IngredientePlatoDTO responseDTO = modelMapper.map(ip, IngredientePlatoDTO.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(ip.getIdIngrediente())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<IngredientePlatoDTO>> listar() {
        List<IngredientePlatoDTO> lista = ipS.list()
                .stream()
                .map(ingredientePlato -> modelMapper.map(ingredientePlato, IngredientePlatoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/plato/{idPlato}")
    public ResponseEntity<List<IngredientePlatoDTO>> listarPorPlato(@PathVariable Long idPlato) {
        List<IngredientePlatoDTO> lista = ipS.listarPorPlato(idPlato)
                .stream()
                .map(ingredientePlato -> modelMapper.map(ingredientePlato, IngredientePlatoDTO.class))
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
        existente.setProducto(producto);
        if ("REEMPLAZADA".equals(existente.getVersionReceta().getEstado())) {
            throw new BusinessException("La versión " + existente.getVersionReceta().getVersion() + " es histórica y no se puede modificar. Crea una nueva versión de la receta.");
        }
        if (pmS.versionUsadaEnMenus(existente.getVersionReceta().getIdVersion())) {
            throw new BusinessException("La versión " + existente.getVersionReceta().getVersion() + " ya se usó en menús: sus ingredientes no se cambian. Crea una nueva versión de la receta.");
        }
        // Usa la versión indicada o la VIGENTE del plato; si el plato aún no tiene versiones, crea la versión 1.
        VersionReceta version;
        if (dto.getIdVersion() != null) {
            version = vrS.listId(dto.getIdVersion())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe la versión de receta con el id: " + dto.getIdVersion()));
            if (!version.getPlato().getIdPlato().equals(plato.getIdPlato())) {
                throw new BusinessException("La versión de receta no pertenece a ese plato.");
            }
        } else {
            version = vrS.obtenerVigente(plato.getIdPlato()).orElse(null);
            if (version == null) {
                version = new VersionReceta();
                version.setPlato(plato);
                version.setVersion(1);
                version.setFechaInicio(java.time.LocalDate.now());
                version.setEstado("VIGENTE");
                vrS.insert(version);
            }
        }
        existente.setVersionReceta(version);
        if ("REEMPLAZADA".equals(existente.getVersionReceta().getEstado())) {
            throw new BusinessException("La versión " + existente.getVersionReceta().getVersion() + " es histórica y no se puede modificar. Crea una nueva versión de la receta.");
        }
        if (pmS.versionUsadaEnMenus(existente.getVersionReceta().getIdVersion())) {
            throw new BusinessException("La versión " + existente.getVersionReceta().getVersion() + " ya se usó en menús: sus ingredientes no se cambian. Crea una nueva versión de la receta.");
        }
        if (ipS.existeProductoEnVersion(existente.getVersionReceta().getIdVersion(), producto.getIdProducto(), existente.getIdIngrediente())) {
            throw new BusinessException("Ese producto ya está en esta versión de la receta.");
        }

        ipS.update(existente);

        return ResponseEntity.ok(modelMapper.map(existente, IngredientePlatoDTO.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        IngredientePlato existente = ipS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El ingrediente no existe!!."));
        if ("REEMPLAZADA".equals(existente.getVersionReceta().getEstado())) {
            throw new BusinessException("La versión " + existente.getVersionReceta().getVersion() + " es histórica y no se puede modificar. Crea una nueva versión de la receta.");
        }
        if (pmS.versionUsadaEnMenus(existente.getVersionReceta().getIdVersion())) {
            throw new BusinessException("La versión " + existente.getVersionReceta().getVersion() + " ya se usó en menús: sus ingredientes no se cambian. Crea una nueva versión de la receta.");
        }
        ipS.delete(existente.getIdIngrediente());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/version/{idVersion}")
    public ResponseEntity<List<IngredientePlatoDTO>> listarPorVersion(@PathVariable Long idVersion) {
        return ResponseEntity.ok(ipS.listarPorVersion(idVersion).stream().map(ingredientePlato -> modelMapper.map(ingredientePlato, IngredientePlatoDTO.class)).toList());
    }

    // ModelMapper toma mal idPlato y no encuentra numeroVersion (están dentro de versionReceta), por eso se completan a mano
}
