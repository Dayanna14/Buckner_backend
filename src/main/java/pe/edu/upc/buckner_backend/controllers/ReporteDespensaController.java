package pe.edu.upc.buckner_backend.controllers;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ReporteDespensaDTO;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.entities.ReporteDespensa;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IUsersRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IProductoService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteDespensaService;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/reportes-despensa")
public class ReporteDespensaController {
    private final IReporteDespensaService rdS;
    private final IProductoService pS;
    private final IUsersRepository uR;

    public ReporteDespensaController(IReporteDespensaService rdS, IProductoService pS, IUsersRepository uR) {
        this.rdS = rdS;
        this.pS = pS;
        this.uR = uR;
    }

    @PostMapping
    public ResponseEntity<ReporteDespensaDTO> registrar(@Valid @RequestBody ReporteDespensaDTO dto) {
        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("El producto no existe!!."));
        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("El usuario no existe!!."));

        ReporteDespensa rd = new ReporteDespensa();
        rd.setFecha(dto.getFecha());
        rd.setTipo(dto.getTipo());
        rd.setProducto(producto);
        rd.setUsuario(usuario);

        rdS.insert(rd);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(rd.getIdReporte())
                .toUri();

        return ResponseEntity.created(location).body(mapToDTO(rd));
    }

    @GetMapping
    public ResponseEntity<List<ReporteDespensaDTO>> listar() {
        List<ReporteDespensaDTO> lista = rdS.list()
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/tipo")
    public ResponseEntity<List<ReporteDespensaDTO>> listarPorTipo(@RequestParam String tipo) {
        List<ReporteDespensaDTO> lista = rdS.listarPorTipo(tipo)
                .stream()
                .map(this::mapToDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ReporteDespensaDTO> actualizar(@Valid @RequestBody ReporteDespensaDTO dto) {
        ReporteDespensa existente = rdS.listId(dto.getIdReporte())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un reporte con el id: " + dto.getIdReporte()));
        Producto producto = pS.listId(dto.getIdProducto())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un producto con el id: " + dto.getIdProducto()));
        Users usuario = uR.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con el id: " + dto.getIdUsuario()));

        existente.setFecha(dto.getFecha());
        existente.setTipo(dto.getTipo());
        existente.setProducto(producto);
        existente.setUsuario(usuario);

        rdS.update(existente);

        return ResponseEntity.ok(mapToDTO(existente));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ReporteDespensa existente = rdS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El reporte no existe!!."));
        rdS.delete(existente.getIdReporte());
        return ResponseEntity.noContent().build();
    }

    private ReporteDespensaDTO mapToDTO(ReporteDespensa rd) {
        ReporteDespensaDTO dto = new ReporteDespensaDTO();
        dto.setIdReporte(rd.getIdReporte());
        dto.setFecha(rd.getFecha());
        dto.setTipo(rd.getTipo());
        dto.setIdProducto(rd.getProducto().getIdProducto());
        dto.setIdUsuario(rd.getUsuario().getId());
        dto.setNombreProducto(rd.getProducto().getNombre());
        dto.setApodoUsuario(rd.getUsuario().getApodo());
        return dto;
    }
}
