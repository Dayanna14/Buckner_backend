package pe.edu.upc.buckner_backend.controllers;


import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;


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
import pe.edu.upc.buckner_backend.dtos.RestriccionPendienteDTO;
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
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/platos-menu")
public class PlatoMenuController {
    private final ModelMapper modelMapper;
    private final IRestriccionAlimentariaService raS;
    private final IPlatoMenuService pmS;
    private final IMenuSemanalService mmS;
    private final IPlatoService plS;
    private final IVersionRecetaService vrS;

    public PlatoMenuController(IPlatoMenuService pmS, IMenuSemanalService mmS, IPlatoService plS, IVersionRecetaService vrS, IRestriccionAlimentariaService raS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.raS = raS;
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

        // Aquí no se usa modelMapper.map(dto, PlatoMenu.class): ModelMapper confunde idVersion del DTO
        // con menu.version y lanza un error de ambigüedad, por eso se arma campo por campo
        PlatoMenu pm = new PlatoMenu();
        pm.setFecha(dto.getFecha());
        pm.setCambiadoPorDelegada(dto.getCambiadoPorDelegada());
        pm.setMenu(menu);
        if (dto.getFecha().isBefore(menu.getFechaInicio()) || dto.getFecha().isAfter(menu.getFechaFin())) {
            throw new BusinessException("La fecha " + dto.getFecha() + " no está dentro del menú semanal ("
                    + menu.getFechaInicio() + " al " + menu.getFechaFin() + ").");
        }
        if ("APROBADO".equals(menu.getEstado()) || "PUBLICADO".equals(menu.getEstado())) {
            throw new BusinessException("El menú está " + menu.getEstado() + " y no se puede modificar sin autorización.");
        }
        // Usa la versión indicada (debe ser de ese plato y estar VIGENTE) o la VIGENTE del plato
        VersionReceta version;
        if (dto.getIdVersion() != null) {
            version = vrS.listId(dto.getIdVersion())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe la versión de receta con el id: " + dto.getIdVersion()));
            if (!version.getPlato().getIdPlato().equals(plato.getIdPlato())) {
                throw new BusinessException("La versión de receta no pertenece a ese plato.");
            }
            if (!"VIGENTE".equals(version.getEstado())) {
                throw new BusinessException("La versión " + version.getVersion() + " no está VIGENTE. Usa la versión vigente del plato.");
            }
        } else {
            version = vrS.obtenerVigente(plato.getIdPlato())
                    .orElseThrow(() -> new BusinessException("El plato " + plato.getNombre()
                            + " no tiene una receta VIGENTE. Registra primero sus ingredientes."));
        }
        pm.setVersionReceta(version);

        pmS.insert(pm);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pm.getIdPlatoMenu())
                .toUri();

        return ResponseEntity.created(location).body(modelMapper.map(pm, PlatoMenuDTO.class));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<PlatoMenuDTO>> listar() {
        List<PlatoMenuDTO> lista = pmS.list()
                .stream()
                .map(platoMenu -> modelMapper.map(platoMenu, PlatoMenuDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<PlatoMenuDTO> buscarId(@PathVariable Long id) {
        PlatoMenu pm = pmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un plato del menú con el id: " + id));
        return ResponseEntity.ok(modelMapper.map(pm, PlatoMenuDTO.class));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/menu/{idMenu}")
    public ResponseEntity<List<PlatoMenuDTO>> listarPorMenu(@PathVariable Long idMenu) {
        List<PlatoMenuDTO> lista = pmS.listarPorMenu(idMenu)
                .stream()
                .map(platoMenu -> modelMapper.map(platoMenu, PlatoMenuDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/fechas")
    public ResponseEntity<List<PlatoMenuDTO>> listarPorRangoFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<PlatoMenuDTO> lista = pmS.listarPorRangoFechas(inicio, fin)
                .stream()
                .map(platoMenu -> modelMapper.map(platoMenu, PlatoMenuDTO.class))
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

        if ("APROBADO".equals(existente.getMenu().getEstado()) || "PUBLICADO".equals(existente.getMenu().getEstado())) {
            throw new BusinessException("El menú está " + existente.getMenu().getEstado() + " y no se puede modificar sin autorización.");
        }
        existente.setFecha(dto.getFecha());
        existente.setCambiadoPorDelegada(dto.getCambiadoPorDelegada());
        existente.setMenu(menu);
        if (dto.getFecha().isBefore(menu.getFechaInicio()) || dto.getFecha().isAfter(menu.getFechaFin())) {
            throw new BusinessException("La fecha " + dto.getFecha() + " no está dentro del menú semanal ("
                    + menu.getFechaInicio() + " al " + menu.getFechaFin() + ").");
        }
        if ("APROBADO".equals(menu.getEstado()) || "PUBLICADO".equals(menu.getEstado())) {
            throw new BusinessException("El menú está " + menu.getEstado() + " y no se puede modificar sin autorización.");
        }
        // Usa la versión indicada (debe ser de ese plato y estar VIGENTE) o la VIGENTE del plato
        VersionReceta version;
        if (dto.getIdVersion() != null) {
            version = vrS.listId(dto.getIdVersion())
                    .orElseThrow(() -> new ResourceNotFoundException("No existe la versión de receta con el id: " + dto.getIdVersion()));
            if (!version.getPlato().getIdPlato().equals(plato.getIdPlato())) {
                throw new BusinessException("La versión de receta no pertenece a ese plato.");
            }
            if (!"VIGENTE".equals(version.getEstado())) {
                throw new BusinessException("La versión " + version.getVersion() + " no está VIGENTE. Usa la versión vigente del plato.");
            }
        } else {
            version = vrS.obtenerVigente(plato.getIdPlato())
                    .orElseThrow(() -> new BusinessException("El plato " + plato.getNombre()
                            + " no tiene una receta VIGENTE. Registra primero sus ingredientes."));
        }
        existente.setVersionReceta(version);

        pmS.update(existente);

        return ResponseEntity.ok(modelMapper.map(existente, PlatoMenuDTO.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PlatoMenu existente = pmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El registro de plato en menú no existe!!."));
        if ("APROBADO".equals(existente.getMenu().getEstado()) || "PUBLICADO".equals(existente.getMenu().getEstado())) {
            throw new BusinessException("El menú está " + existente.getMenu().getEstado() + " y no se puede modificar sin autorización.");
        }
        pmS.delete(existente.getIdPlatoMenu());
        return ResponseEntity.noContent().build();
    }

    // RN-56 / HU-036: restricciones de los platos del menú que aún no tienen alternativa registrada
    @GetMapping("/restricciones-pendientes/{idMenu}")
    public ResponseEntity<List<RestriccionPendienteDTO>> restriccionesPendientes(@PathVariable Long idMenu) {
        List<RestriccionPendienteDTO> lista = raS.restriccionesPendientesPorMenu(idMenu)
                .stream()
                .map(item -> {
                    RestriccionPendienteDTO dto = new RestriccionPendienteDTO();
                    dto.setIdPlatoMenu(((Number) item[0]).longValue());
                    dto.setFecha((LocalDate) item[1]);
                    dto.setPlato((String) item[2]);
                    dto.setApodo((String) item[3]);
                    dto.setRestriccion((String) item[4]);
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }
}
