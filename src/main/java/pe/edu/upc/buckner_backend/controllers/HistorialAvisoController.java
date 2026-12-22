package pe.edu.upc.buckner_backend.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.HistorialAvisoDTO;
import pe.edu.upc.buckner_backend.entities.HistorialAviso;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IHistorialAvisoService;

import java.util.List;

// RF-120: el historial lo escribe el sistema al modificar o retirar un aviso; aquí solo se consulta
@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/historial-avisos")
public class HistorialAvisoController {
    private final ModelMapper modelMapper;
    private final IHistorialAvisoService haS;

    public HistorialAvisoController(IHistorialAvisoService haS, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.haS = haS;
    }

    @GetMapping
    public ResponseEntity<List<HistorialAvisoDTO>> listar() {
        List<HistorialAvisoDTO> lista = haS.list()
                .stream()
                .map(historialAviso -> modelMapper.map(historialAviso, HistorialAvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistorialAvisoDTO> buscarId(@PathVariable Long id) {
        HistorialAviso historialAviso = haS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El historial de aviso no existe con el id: " + id));
        HistorialAvisoDTO responseDTO = modelMapper.map(historialAviso, HistorialAvisoDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    // CA-HU076-04 y 08: versiones anteriores de un aviso y quién hizo cada cambio
    @GetMapping("/aviso/{idAviso}")
    public ResponseEntity<List<HistorialAvisoDTO>> listarPorAviso(@PathVariable Long idAviso) {
        List<HistorialAvisoDTO> lista = haS.listarPorAviso(idAviso)
                .stream()
                .map(historialAviso -> modelMapper.map(historialAviso, HistorialAvisoDTO.class))
                .toList();
        return ResponseEntity.ok(lista);
    }
}
