package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoRestriccionService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IIngredientePlatoService;

import pe.edu.upc.buckner_backend.exceptions.BusinessException;

import pe.edu.upc.buckner_backend.servicesinterfaces.IVersionRecetaService;

import pe.edu.upc.buckner_backend.entities.VersionReceta;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.PlatoMenuDTO;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.entities.Plato;
import pe.edu.upc.buckner_backend.entities.PlatoMenu;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuSemanalService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoService;

@RestController
@RequestMapping("/api/platos-menu")
public class PlatoMenuController {
    private final IProductoRestriccionService prS;
    private final IRestriccionAlimentariaService raS;
    private final IIngredientePlatoService ipS;
    private final IPlatoMenuService pmS;
    private final IMenuSemanalService mmS;
    private final IPlatoService plS;
    private final IVersionRecetaService vrS;

    public PlatoMenuController(IPlatoMenuService pmS, IMenuSemanalService mmS, IPlatoService plS, IVersionRecetaService vrS, IIngredientePlatoService ipS, IRestriccionAlimentariaService raS, IProductoRestriccionService prS) {
        this.prS = prS;
        this.raS = raS;
        this.ipS = ipS;
        this.vrS = vrS;
        this.pmS = pmS;
        this.mmS = mmS;
        this.plS = plS;
    }

    @PostMapping
    public ResponseEntity<PlatoMenuDTO> registrar(@Valid @RequestBody PlatoMenuDTO dto) {
        MenuSemanal menu = mmS.listId(dto.getIdMenu())
                .orElseThrow(() -> new ResourceNotFoundException("El menú no existe!!."));
        Plato plato = plS.listId(dto.getIdPlato())
                .orElseThrow(() -> new ResourceNotFoundException("El plato no existe!!."));

        PlatoMenu pm = new PlatoMenu();
        pm.setFecha(dto.getFecha());
        pm.setCambiadoPorDelegada(dto.getCambiadoPorDelegada());
        pm.setMenu(menu);
        validarFechaEnMenu(dto.getFecha(), menu);
        validarMenuEditable(menu);
        pm.setVersionReceta(resolverVersion(dto.getIdVersion(), plato));
        validarRestricciones(pm.getVersionReceta());

        pmS.insert(pm);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pm.getIdPlatoMenu())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(pm));
    }

    @GetMapping
    public ResponseEntity<List<PlatoMenuDTO>> listar() {
        List<PlatoMenuDTO> lista = pmS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/menu/{idMenu}")
    public ResponseEntity<List<PlatoMenuDTO>> listarPorMenu(@PathVariable Long idMenu) {
        List<PlatoMenuDTO> lista = pmS.listarPorMenu(idMenu)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/fechas")
    public ResponseEntity<List<PlatoMenuDTO>> listarPorRangoFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<PlatoMenuDTO> lista = pmS.listarPorRangoFechas(inicio, fin)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<PlatoMenuDTO> actualizar(@Valid @RequestBody PlatoMenuDTO dto) {
        PlatoMenu existente = pmS.listId(dto.getIdPlatoMenu())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un plato en menú con el id: " + dto.getIdPlatoMenu()));

        MenuSemanal menu = mmS.listId(dto.getIdMenu())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un menú con el id: " + dto.getIdMenu()));

        Plato plato = plS.listId(dto.getIdPlato())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un plato con el id: " + dto.getIdPlato()));

        validarMenuEditable(existente.getMenu());
        existente.setFecha(dto.getFecha());
        existente.setCambiadoPorDelegada(dto.getCambiadoPorDelegada());
        existente.setMenu(menu);
        validarFechaEnMenu(dto.getFecha(), menu);
        validarMenuEditable(menu);
        existente.setVersionReceta(resolverVersion(dto.getIdVersion(), plato));
        validarRestricciones(existente.getVersionReceta());

        pmS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PlatoMenu existente = pmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El registro de plato en menú no existe!!."));
        validarMenuEditable(existente.getMenu());
        pmS.delete(existente.getIdPlatoMenu());
        return ResponseEntity.noContent().build();
    }

    // No se cambian platos de un menú APROBADO o PUBLICADO sin que antes lo devuelvan
    private void validarMenuEditable(MenuSemanal menu) {
        if ("APROBADO".equals(menu.getEstado()) || "PUBLICADO".equals(menu.getEstado())) {
            throw new BusinessException("El menú está " + menu.getEstado() + " y no se puede modificar sin autorización.");
        }
    }

    // El plato debe caer dentro de la semana del menú
    private void validarFechaEnMenu(LocalDate fecha, MenuSemanal menu) {
        if (fecha.isBefore(menu.getFechaInicio()) || fecha.isAfter(menu.getFechaFin())) {
            throw new BusinessException("La fecha " + fecha + " no está dentro del menú semanal ("
                    + menu.getFechaInicio() + " al " + menu.getFechaFin() + ").");
        }
    }

    // Usa la versión indicada (debe ser de ese plato) o la VIGENTE del plato
    private VersionReceta resolverVersion(Long idVersion, Plato plato) {
        if (idVersion != null) {
            VersionReceta v = vrS.listId(idVersion)
                    .orElseThrow(() -> new ResourceNotFoundException("No existe la versión de receta con el id: " + idVersion));
            if (!v.getPlato().getIdPlato().equals(plato.getIdPlato())) {
                throw new BusinessException("La versión de receta no pertenece a ese plato.");
            }
            if (!"VIGENTE".equals(v.getEstado())) {
                throw new BusinessException("La versión " + v.getVersion() + " no está VIGENTE. Usa la versión vigente del plato.");
            }
            return v;
        }
        return vrS.obtenerVigente(plato.getIdPlato())
                .orElseThrow(() -> new BusinessException("El plato " + plato.getNombre()
                        + " no tiene una receta VIGENTE. Registra primero sus ingredientes."));
    }

    private PlatoMenuDTO mapToDTO(PlatoMenu pm) {
        PlatoMenuDTO dto = new PlatoMenuDTO();
        dto.setIdPlatoMenu(pm.getIdPlatoMenu());
        dto.setFecha(pm.getFecha());
        dto.setCambiadoPorDelegada(pm.getCambiadoPorDelegada());
        dto.setIdMenu(pm.getMenu().getIdMenuSemanal());
        dto.setIdPlato(pm.getVersionReceta().getPlato().getIdPlato());
        dto.setNombrePlato(pm.getVersionReceta().getPlato().getNombre());
        dto.setTipoProteina(pm.getVersionReceta().getPlato().getTipoProteina());
        dto.setIdVersion(pm.getVersionReceta().getIdVersion());
        dto.setNumeroVersion(pm.getVersionReceta().getVersion());
        return dto;
    }

    // Ningún ingrediente del plato puede chocar con una restricción alimentaria activa de una usuaria habilitada
    private void validarRestricciones(VersionReceta version) {
        java.util.Set<Long> productos = ipS.listarPorVersion(version.getIdVersion()).stream()
                .map(i -> i.getProducto().getIdProducto())
                .collect(java.util.stream.Collectors.toSet());
        for (var restriccion : raS.listarTodasActivas()) {
            for (var pr : prS.listarPorRestriccion(restriccion.getIdRestriccion())) {
                if (productos.contains(pr.getProducto().getIdProducto())) {
                    throw new BusinessException("El plato contiene " + pr.getProducto().getNombre()
                            + ", incompatible con la restricción \"" + restriccion.getDescripcion()
                            + "\" de " + restriccion.getUser().getApodo() + ".");
                }
            }
        }
    }
}
