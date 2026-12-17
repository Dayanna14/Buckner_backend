package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.MenuMensualDTO;
import pe.edu.upc.buckner_backend.entities.MenuMensual;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IUsersRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuMensualService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/menus")
public class MenuMensualController {
    private final IMenuMensualService mmS;
    private final IUsersRepository uR;

    public MenuMensualController(IMenuMensualService mmS, IUsersRepository uR) {
        this.mmS = mmS;
        this.uR = uR;
    }

    @PostMapping
    public ResponseEntity<MenuMensualDTO> registrar(@Valid @RequestBody MenuMensualDTO dto) {
        Users delegada = uR.findById(dto.getIdDelegada())
                .orElseThrow(() -> new ResourceNotFoundException("La delegada no existe!!."));

        MenuMensual menu = new MenuMensual();
        menu.setMes(dto.getMes());
        menu.setFechaPublicacion(dto.getFechaPublicacion());
        menu.setPublicadoAutomatico(dto.getPublicadoAutomatico());
        menu.setDelegada(delegada);

        mmS.insert(menu);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(menu.getIdMenu())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(menu));
    }

    @GetMapping
    public ResponseEntity<List<MenuMensualDTO>> listar() {
        List<MenuMensualDTO> lista = mmS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuMensualDTO> buscarId(@PathVariable Long id) {
        MenuMensual menu = mmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el menú con el id: " + id));
        return ResponseEntity.ok(mapToDTO(menu));
    }

    @GetMapping("/mes")
    public ResponseEntity<List<MenuMensualDTO>> obtenerPorMes(@RequestParam String mes) {
        List<MenuMensualDTO> lista = mmS.obtenerPorMes(mes)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<MenuMensualDTO> actualizar(@Valid @RequestBody MenuMensualDTO dto) {
        MenuMensual existente = mmS.listId(dto.getIdMenu())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un menú con el id: " + dto.getIdMenu()));

        Users delegada = uR.findById(dto.getIdDelegada())
                .orElseThrow(() -> new ResourceNotFoundException("No existe una delegada con el id: " + dto.getIdDelegada()));

        existente.setMes(dto.getMes());
        existente.setFechaPublicacion(dto.getFechaPublicacion());
        existente.setPublicadoAutomatico(dto.getPublicadoAutomatico());
        existente.setDelegada(delegada);

        mmS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        MenuMensual existente = mmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El menú no existe!!."));
        mmS.delete(existente.getIdMenu());
        return ResponseEntity.noContent().build();
    }

    private MenuMensualDTO mapToDTO(MenuMensual menu) {
        MenuMensualDTO dto = new MenuMensualDTO();
        dto.setIdMenu(menu.getIdMenu());
        dto.setMes(menu.getMes());
        dto.setFechaPublicacion(menu.getFechaPublicacion());
        dto.setPublicadoAutomatico(menu.getPublicadoAutomatico());
        dto.setIdDelegada(menu.getDelegada().getId());
        dto.setApodoDelegada(menu.getDelegada().getApodo());
        return dto;
    }
}
