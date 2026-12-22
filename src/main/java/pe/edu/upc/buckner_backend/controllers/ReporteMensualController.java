package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IGastoService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.dtos.ReporteMensualDTO;
import pe.edu.upc.buckner_backend.entities.ReporteMensual;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IReporteMensualService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.time.LocalDateTime;
import java.net.URI;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('ADMIN')")
@RequestMapping("/api/reportes-mensuales")
public class ReporteMensualController {
    private final ModelMapper modelMapper;
    private final IGastoService gS;
    private final IReporteMensualService rmS;
    private final IUsersService uS;

    public ReporteMensualController(IReporteMensualService rmS, IUsersService uS, IGastoService gS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.gS = gS;
        this.rmS = rmS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<ReporteMensualDTO> registrar(@Valid @RequestBody ReporteMensualDTO dto) {
        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        ReporteMensual x = modelMapper.map(dto, ReporteMensual.class);
        x.setIdReporte(null); // el front envía id 0 al registrar
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setGeneradoPor(generadoPor);
        if (x.getEstado() == null) {
            x.setEstado("BORRADOR");
        }
        if (x.getVersion() == null) {
            x.setVersion(1);
        }
        if (x.getFechaGeneracion() == null) {
            x.setFechaGeneracion(LocalDateTime.now());
        }

        if ("APROBADO".equals(x.getEstado())) {
            throw new BusinessException("El reporte se aprueba en /api/aprobaciones-reporte.");
        }
        // El total del reporte es la suma de los gastos del mes que no están anulados
        java.time.LocalDate inicio = java.time.LocalDate.parse(x.getMes() + "-01");
        x.setTotalGastos(gS.sumarPorRango(inicio, inicio.withDayOfMonth(inicio.lengthOfMonth())));
        rmS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdReporte())
                .toUri();

        ReporteMensualDTO responseDTO = modelMapper.map(x, ReporteMensualDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<List<ReporteMensualDTO>> listar() {
        List<ReporteMensualDTO> lista = rmS.list()
                .stream()
                .map(reporteMensual -> modelMapper.map(reporteMensual, ReporteMensualDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReporteMensualDTO> buscarId(@PathVariable Long id) {
        ReporteMensual x = rmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual no existe."));
        ReporteMensualDTO responseDTO = modelMapper.map(x, ReporteMensualDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/mes/{mes}")
    public ResponseEntity<List<ReporteMensualDTO>> listarPorMes(@PathVariable String mes) {
        List<ReporteMensualDTO> lista = rmS.listarPorMes(mes)
                .stream()
                .map(reporteMensual -> modelMapper.map(reporteMensual, ReporteMensualDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<ReporteMensualDTO> actualizar(@Valid @RequestBody ReporteMensualDTO dto) {
        ReporteMensual existente = rmS.listId(dto.getIdReporte())
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual con id " + dto.getIdReporte() + " no existe."));

        if ("APROBADO".equals(existente.getEstado())) {
            throw new BusinessException("El reporte está APROBADO y no se puede modificar directamente.");
        }
        if ("APROBADO".equalsIgnoreCase(dto.getEstado())) {
            throw new BusinessException("El reporte se aprueba en /api/aprobaciones-reporte.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        existente.setMes(dto.getMes());
        existente.setVersion(dto.getVersion());
        existente.setTotalGastos(dto.getTotalGastos());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setGeneradoPor(generadoPor);
        existente.setFechaGeneracion(dto.getFechaGeneracion());
        if (existente.getEstado() == null) {
            existente.setEstado("BORRADOR");
        }
        if (existente.getVersion() == null) {
            existente.setVersion(1);
        }
        if (existente.getFechaGeneracion() == null) {
            existente.setFechaGeneracion(LocalDateTime.now());
        }

        // El total del reporte es la suma de los gastos del mes que no están anulados
        java.time.LocalDate inicio = java.time.LocalDate.parse(existente.getMes() + "-01");
        existente.setTotalGastos(gS.sumarPorRango(inicio, inicio.withDayOfMonth(inicio.lengthOfMonth())));
        rmS.update(existente);
        ReporteMensualDTO responseDTO = modelMapper.map(existente, ReporteMensualDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ReporteMensual x = rmS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El reporte mensual no existe."));
        if ("APROBADO".equals(x.getEstado())) {
            throw new BusinessException("Un reporte APROBADO no se puede eliminar.");
        }
        rmS.delete(x.getIdReporte());
        return ResponseEntity.noContent().build();
    }
}
