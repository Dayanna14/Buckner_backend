package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.ReporteDespensaInsertDTO;
import pe.edu.upc.buckner_backend.dtos.ReporteDespensaListDTO;
import pe.edu.upc.buckner_backend.entities.ReporteDespensa;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteDespensaService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reportes-despensa")
public class ReporteDespensaController {
    private final IReporteDespensaService service;
    private final ModelMapper modelMapper;

    public ReporteDespensaController(IReporteDespensaService service, ModelMapper modelMapper) {
        this.service = service;
        this.modelMapper = modelMapper;
    }

    // ===== CRUD =====

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public List<ReporteDespensaListDTO> listar() {
        return service.list().stream()
                .map(x -> modelMapper.map(x, ReporteDespensaListDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
    public ReporteDespensaListDTO listarId(@PathVariable int id) {
        return modelMapper.map(service.listId(id), ReporteDespensaListDTO.class);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ResponseEntity<ReporteDespensaListDTO> insertar(@Valid @RequestBody ReporteDespensaInsertDTO dto) {
        ReporteDespensa reporteDespensa = modelMapper.map(dto, ReporteDespensa.class);
        ReporteDespensa guardado = service.insert(reporteDespensa);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(modelMapper.map(guardado, ReporteDespensaListDTO.class));
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA','USUARIA')")
    public ReporteDespensaListDTO modificar(@Valid @RequestBody ReporteDespensaInsertDTO dto) {
        ReporteDespensa reporteDespensa = modelMapper.map(dto, ReporteDespensa.class);
        return modelMapper.map(service.update(reporteDespensa), ReporteDespensaListDTO.class);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
