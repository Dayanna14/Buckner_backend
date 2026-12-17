package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ParticipacionActividadDTO;
import pe.edu.upc.buckner_backend.entities.ParticipacionActividad;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IParticipacionActividadService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/participaciones")
public class ParticipacionActividadController {
    private final ModelMapper modelMapper;
    private final IParticipacionActividadService paS;
    private final IUsersService uS;

    public ParticipacionActividadController(ModelMapper modelMapper, IParticipacionActividadService paS, IUsersService uS) {
        this.modelMapper = modelMapper;
        this.paS = paS;
        this.uS = uS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<ParticipacionActividadDTO>> listar() {
        List<ParticipacionActividadDTO> lista = paS.list()
                .stream()
                .map(p -> {
                    ParticipacionActividadDTO dto = modelMapper.map(p, ParticipacionActividadDTO.class);
                    dto.setIdUsuario(p.getUser().getId());
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<ParticipacionActividadDTO> registrar(@Valid @RequestBody ParticipacionActividadDTO dto) {
        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria no existe."));

        String actividadNormalizada = dto.getTipoActividad().toUpperCase();

        if (paS.existeActividadEnUsuario(user.getId(), actividadNormalizada)) {
            throw new BusinessException("La usuaria ya tiene registrada la actividad " + actividadNormalizada);
        }

        ParticipacionActividad pa = new ParticipacionActividad();
        pa.setTipoActividad(actividadNormalizada);
        pa.setActiva(dto.getActiva() != null ? dto.getActiva() : true);
        pa.setUser(user);

        paS.insert(pa);

        ParticipacionActividadDTO responseDTO = modelMapper.map(pa, ParticipacionActividadDTO.class);
        responseDTO.setIdUsuario(user.getId());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(pa.getIdParticipacion())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping
    public ResponseEntity<ParticipacionActividadDTO> actualizar(@Valid @RequestBody ParticipacionActividadDTO dto) {
        ParticipacionActividad existente = paS.listId(dto.getIdParticipacion())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la participación con el id: " + dto.getIdParticipacion()));

        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + dto.getIdUsuario()));

        existente.setTipoActividad(dto.getTipoActividad().toUpperCase());
        existente.setActiva(dto.getActiva());
        existente.setUser(user);

        paS.update(existente);

        ParticipacionActividadDTO responseDTO = modelMapper.map(existente, ParticipacionActividadDTO.class);
        responseDTO.setIdUsuario(user.getId());
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ParticipacionActividad pa = paS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La participación no existe."));

        paS.delete(pa.getIdParticipacion());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<ParticipacionActividadDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<ParticipacionActividadDTO> lista = paS.listarPorUsuario(idUsuario)
                .stream()
                .map(p -> {
                    ParticipacionActividadDTO dto = modelMapper.map(p, ParticipacionActividadDTO.class);
                    dto.setIdUsuario(p.getUser().getId());
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }
}
