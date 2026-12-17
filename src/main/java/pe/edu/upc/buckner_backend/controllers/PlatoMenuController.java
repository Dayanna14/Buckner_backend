package pe.edu.upc.buckner_backend.controllers;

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
    private final IPlatoMenuService pmS;
    private final IMenuSemanalService mmS;
    private final IPlatoService plS;

    public PlatoMenuController(IPlatoMenuService pmS, IMenuSemanalService mmS, IPlatoService plS) {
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
        pm.setPlato(plato);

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

        existente.setFecha(dto.getFecha());
        existente.setCambiadoPorDelegada(dto.getCambiadoPorDelegada());
        existente.setMenu(menu);
        existente.setPlato(plato);

        pmS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PlatoMenu existente = pmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El registro de plato en menú no existe!!."));
        pmS.delete(existente.getIdPlatoMenu());
        return ResponseEntity.noContent().build();
    }

    private PlatoMenuDTO mapToDTO(PlatoMenu pm) {
        PlatoMenuDTO dto = new PlatoMenuDTO();
        dto.setIdPlatoMenu(pm.getIdPlatoMenu());
        dto.setFecha(pm.getFecha());
        dto.setCambiadoPorDelegada(pm.getCambiadoPorDelegada());
        dto.setIdMenu(pm.getMenu().getIdMenuSemanal());
        dto.setIdPlato(pm.getPlato().getIdPlato());
        dto.setNombrePlato(pm.getPlato().getNombre());
        dto.setTipoProteina(pm.getPlato().getTipoProteina());
        return dto;
    }
}
