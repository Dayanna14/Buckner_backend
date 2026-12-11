package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ComprobanteInsertDTO;
import pe.edu.upc.buckner_backend.dtos.ComprobanteListDTO;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteController {
    private final IComprobanteService service;
    private final ModelMapper modelMapper;

    public ComprobanteController(IComprobanteService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public List<ComprobanteListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, ComprobanteListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ComprobanteListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), ComprobanteListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ResponseEntity<ComprobanteListDTO> insertar(@Valid @RequestBody ComprobanteInsertDTO dto) {
        Comprobante comprobante = modelMapper.map(dto, Comprobante.class);
        Comprobante guardado = service.insert(comprobante);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, ComprobanteListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ComprobanteListDTO modificar(@Valid @RequestBody ComprobanteInsertDTO dto) {
        Comprobante comprobante = modelMapper.map(dto, Comprobante.class);
        return modelMapper.map(service.update(comprobante), ComprobanteListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Consultas propias =====

    @GetMapping("/existe")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public boolean existeFactura(@RequestParam String serie, @RequestParam String numero) {
        return service.existeFactura(serie, numero);
    }

    @GetMapping("/vueltos-pendientes")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public List<ComprobanteListDTO> vueltosPorRecibir() {
        return service.vueltosPorRecibir().stream()
                .map(x -> modelMapper.map(x, ComprobanteListDTO.class))
                .collect(Collectors.toList());
    }
}
