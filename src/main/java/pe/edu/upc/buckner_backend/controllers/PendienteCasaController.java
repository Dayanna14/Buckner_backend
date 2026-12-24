package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.PendienteCasaDTO;
import pe.edu.upc.buckner_backend.dtos.ResponderPendienteDTO;
import pe.edu.upc.buckner_backend.dtos.RespuestaPendienteDTO;
import pe.edu.upc.buckner_backend.entities.PendienteCasa;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPendienteCasaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.util.List;

// Platos sucios, cosas sin guardar, «¿de quién es?», «no tocar» y «hay para todas»
@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/pendientes")
public class PendienteCasaController {
    private final IPendienteCasaService pS;
    private final IUsersService uS;
    private final UsuariaActual usuariaActual;
    private final ModelMapper modelMapper;

    public PendienteCasaController(IPendienteCasaService pS, IUsersService uS, UsuariaActual usuariaActual, ModelMapper modelMapper) {
        this.pS = pS;
        this.uS = uS;
        this.usuariaActual = usuariaActual;
        this.modelMapper = modelMapper;
    }

    private Users yo() {
        return usuariaActual.obtener().orElseThrow(() -> new ResourceNotFoundException("No se encontró tu usuaria."));
    }

    private PendienteCasa buscar(Long id) {
        return pS.listId(id).orElseThrow(() -> new ResourceNotFoundException("El pendiente no existe con el id: " + id));
    }

    private List<PendienteCasaDTO> aDTO(List<PendienteCasa> lista) {
        return lista.stream().map(p -> modelMapper.map(p, PendienteCasaDTO.class)).toList();
    }

    @PostMapping
    public ResponseEntity<PendienteCasaDTO> registrar(@Valid @RequestBody PendienteCasaDTO dto) {
        PendienteCasa p = new PendienteCasa();
        p.setTipo(dto.getTipo().trim().toUpperCase());
        p.setLugar(limpio(dto.getLugar()));
        p.setMensaje(limpio(dto.getMensaje()));
        p.setUrlFoto(limpio(dto.getUrlFoto()));
        p.setReportadoPor(yo()); // siempre quien inició sesión
        if (dto.getIdResponsable() != null) {
            p.setResponsable(uS.listId(dto.getIdResponsable())
                    .filter(u -> Boolean.TRUE.equals(u.getEnabled()))
                    .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdResponsable() + " no existe o está inactiva.")));
        }
        pS.insert(p);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(p.getIdPendiente())
                .toUri();
        return ResponseEntity.created(location).body(modelMapper.map(p, PendienteCasaDTO.class));
    }

    // Los últimos 100: abiertos y resueltos
    @GetMapping
    public ResponseEntity<List<PendienteCasaDTO>> listar() {
        return ResponseEntity.ok(aDTO(pS.list()));
    }

    @GetMapping("/abiertos")
    public ResponseEntity<List<PendienteCasaDTO>> listarAbiertos() {
        return ResponseEntity.ok(aDTO(pS.listarAbiertos()));
    }

    // Los que me falta responder a mí
    @GetMapping("/por-responder")
    public ResponseEntity<List<PendienteCasaDTO>> listarPorResponder() {
        return ResponseEntity.ok(aDTO(pS.listarPorResponder(yo().getId())));
    }

    @PutMapping("/{id}/visto")
    public ResponseEntity<Void> marcarVisto(@PathVariable Long id) {
        pS.marcarVisto(buscar(id), yo());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/responder")
    public ResponseEntity<PendienteCasaDTO> responder(@PathVariable Long id, @Valid @RequestBody ResponderPendienteDTO dto) {
        PendienteCasa p = buscar(id);
        pS.responder(p, yo(), dto.getRespuesta().trim().toUpperCase());
        return ResponseEntity.ok(modelMapper.map(p, PendienteCasaDTO.class));
    }

    // Lo cierra la responsable, quien lo reportó, la delegada o la administración
    @PutMapping("/{id}/resolver")
    public ResponseEntity<PendienteCasaDTO> resolver(@PathVariable Long id) {
        PendienteCasa p = buscar(id);
        Users yo = yo();
        boolean responsable = p.getResponsable() != null && p.getResponsable().getId().equals(yo.getId());
        if (!responsable && !puedeVerDetalle(p, yo)) {
            throw new AccessDeniedException("Solo puede cerrarlo la responsable o quien lo reportó.");
        }
        pS.resolver(p, yo);
        return ResponseEntity.ok(modelMapper.map(p, PendienteCasaDTO.class));
    }

    // Quién lo vio, a qué hora y qué respondió: solo quien reportó, la delegada y la administración
    @GetMapping("/{id}/respuestas")
    public ResponseEntity<List<RespuestaPendienteDTO>> listarRespuestas(@PathVariable Long id) {
        PendienteCasa p = buscar(id);
        if (!puedeVerDetalle(p, yo())) {
            throw new AccessDeniedException("Solo puede verlo quien reportó, la delegada o la administración.");
        }
        return ResponseEntity.ok(pS.listarRespuestas(id).stream()
                .map(r -> modelMapper.map(r, RespuestaPendienteDTO.class))
                .toList());
    }

    private boolean puedeVerDetalle(PendienteCasa p, Users yo) {
        return usuariaActual.esAdmin() || usuariaActual.tieneRol("DELEGADA") || p.getReportadoPor().getId().equals(yo.getId());
    }

    private String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
