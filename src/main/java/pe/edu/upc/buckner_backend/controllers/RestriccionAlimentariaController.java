package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.RestriccionAlimentariaDTO;
import pe.edu.upc.buckner_backend.entities.RestriccionAlimentaria;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/restricciones")
public class RestriccionAlimentariaController {
    private final ModelMapper modelMapper;
    private final IRestriccionAlimentariaService raS;
    private final IUsersService uS;
    private final INotificacionService nS;

    public RestriccionAlimentariaController(ModelMapper modelMapper, IRestriccionAlimentariaService raS, IUsersService uS, INotificacionService nS) {
        this.nS = nS;
        this.modelMapper = modelMapper;
        this.raS = raS;
        this.uS = uS;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<RestriccionAlimentariaDTO>> listar() {
        List<RestriccionAlimentariaDTO> lista = raS.list()
                .stream()
                .map(r -> {
                    RestriccionAlimentariaDTO dto = modelMapper.map(r, RestriccionAlimentariaDTO.class);
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<RestriccionAlimentariaDTO> buscarId(@PathVariable Long id) {
        RestriccionAlimentaria r = raS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La restricción alimentaria no existe."));

        RestriccionAlimentariaDTO dto = modelMapper.map(r, RestriccionAlimentariaDTO.class);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<RestriccionAlimentariaDTO> registrar(@Valid @RequestBody RestriccionAlimentariaDTO dto) {
        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria no existe."));

        RestriccionAlimentaria ra = modelMapper.map(dto, RestriccionAlimentaria.class);
        ra.setIdRestriccion(null); // el front envía id 0 al registrar
        ra.setActiva(dto.getActiva() != null ? dto.getActiva() : true);
        ra.setUser(user);

        raS.insert(ra);
        avisarDelegada(user);

        RestriccionAlimentariaDTO responseDTO = modelMapper.map(ra, RestriccionAlimentariaDTO.class);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(ra.getIdRestriccion())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    @PutMapping
    public ResponseEntity<RestriccionAlimentariaDTO> actualizar(@Valid @RequestBody RestriccionAlimentariaDTO dto) {
        RestriccionAlimentaria existente = raS.listId(dto.getIdRestriccion())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la restricción con el id: " + dto.getIdRestriccion()));

        Users user = uS.listId(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe la usuaria con el id: " + dto.getIdUsuario()));

        boolean cambia = Boolean.TRUE.equals(dto.getActiva())
                && (!Boolean.TRUE.equals(existente.getActiva()) || !existente.getDescripcion().equals(dto.getDescripcion()));
        existente.setDescripcion(dto.getDescripcion());
        existente.setObservaciones(dto.getObservaciones());
        existente.setActiva(dto.getActiva());
        existente.setUser(user);

        raS.update(existente);
        if (cambia) {
            avisarDelegada(user);
        }

        RestriccionAlimentariaDTO responseDTO = modelMapper.map(existente, RestriccionAlimentariaDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // Quien arma el menú se entera al momento. El aviso no dice cuál es: es un dato de salud y se ve en la pantalla del celular
    private void avisarDelegada(Users user) {
        for (Users d : uS.buscarPorRolYEstado("DELEGADA", true)) {
            nS.notificar(d, "RESTRICCION", user.getApodo() + " tiene una restricción de comida nueva. Mírala antes de armar el menú.", user.getId());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        RestriccionAlimentaria ra = raS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("La restricción alimentaria no existe."));

        raS.delete(ra.getIdRestriccion());
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<RestriccionAlimentariaDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        List<RestriccionAlimentariaDTO> lista = raS.listarActivasPorUsuario(idUsuario)
                .stream()
                .map(r -> {
                    RestriccionAlimentariaDTO dto = modelMapper.map(r, RestriccionAlimentariaDTO.class);
                    return dto;
                })
                .toList();

        return ResponseEntity.ok(lista);
    }
}
