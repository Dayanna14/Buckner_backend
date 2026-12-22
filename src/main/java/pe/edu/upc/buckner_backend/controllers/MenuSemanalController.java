package pe.edu.upc.buckner_backend.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import pe.edu.upc.buckner_backend.servicesinterfaces.IRestriccionAlimentariaService;

import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoMenuService;

import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.upc.buckner_backend.automatizaciones.GeneradorMenuSemanal;
import pe.edu.upc.buckner_backend.dtos.PlatoRepetidoDTO;
import pe.edu.upc.buckner_backend.dtos.MenuSemanalDTO;
import pe.edu.upc.buckner_backend.securities.UsuariaActual;
import org.springframework.format.annotation.DateTimeFormat;
import pe.edu.upc.buckner_backend.entities.MenuSemanal;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.exceptions.BusinessException;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.servicesinterfaces.IMenuSemanalService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@PreAuthorize("hasAnyAuthority('ADMIN','DELEGADA')")
@RequestMapping("/api/menus-semanales")
public class MenuSemanalController {
    private final ModelMapper modelMapper;
    private final IRestriccionAlimentariaService raS;
    private final IPlatoMenuService pmS;
    private final IMenuSemanalService msS;
    private final IUsersService uS;
    private final GeneradorMenuSemanal generador;
    private final UsuariaActual usuariaActual;

    public MenuSemanalController(IMenuSemanalService msS, IUsersService uS, IPlatoMenuService pmS, IRestriccionAlimentariaService raS,
                                 GeneradorMenuSemanal generador, UsuariaActual usuariaActual, ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
        this.generador = generador;
        this.usuariaActual = usuariaActual;
        this.raS = raS;
        this.pmS = pmS;
        this.msS = msS;
        this.uS = uS;
    }

    @PostMapping
    public ResponseEntity<MenuSemanalDTO> registrar(@Valid @RequestBody MenuSemanalDTO dto) {
        if ("APROBADO".equalsIgnoreCase(dto.getEstado()) || "PUBLICADO".equalsIgnoreCase(dto.getEstado())) {
            throw new BusinessException("Un menú nuevo no puede crearse como APROBADO o PUBLICADO.");
        }
        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        MenuSemanal x = modelMapper.map(dto, MenuSemanal.class);
        x.setIdMenuSemanal(null); // el front envía id 0 al registrar
        x.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        x.setGeneradoPor(generadoPor);
        if (x.getEstado() == null) {
            x.setEstado("BORRADOR");
        }
        if (x.getVersion() == null) {
            x.setVersion(1);
        }
        if (x.getPublicadoAutomatico() == null) {
            x.setPublicadoAutomatico(false);
        }

        if (msS.existeCruce(x.getFechaInicio(), x.getFechaFin(), null)) {
            throw new BusinessException("Ya existe un menú semanal que se cruza con las fechas " + x.getFechaInicio() + " al " + x.getFechaFin() + ".");
        }
        msS.insert(x);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(x.getIdMenuSemanal())
                .toUri();

        MenuSemanalDTO responseDTO = modelMapper.map(x, MenuSemanalDTO.class);
        return ResponseEntity.created(location).body(responseDTO);
    }

    // HU-034: botón "Generar menú". Crea la propuesta de la semana que contiene la fecha (lunes a sábado)
    // y la deja PROPUESTO para que el equipo la revise y apruebe.
    @PostMapping("/generar")
    public ResponseEntity<MenuSemanalDTO> generar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "false") boolean regenerar) {
        Users solicitante = usuariaActual.obtener()
                .orElseThrow(() -> new BusinessException("No se identificó a la usuaria que genera el menú."));
        MenuSemanal menu = generador.generar(fecha, regenerar, solicitante);
        MenuSemanalDTO responseDTO = modelMapper.map(menu, MenuSemanalDTO.class);

        return ResponseEntity.ok(responseDTO);
    }

    // RN-55 / HU-034: platos del menú que ya se prepararon en los últimos días (30 por defecto)
    @GetMapping("/repetidos/{idMenu}")
    public ResponseEntity<List<PlatoRepetidoDTO>> platosRepetidos(@PathVariable Long idMenu,
                                                                 @RequestParam(defaultValue = "30") int dias) {
        List<PlatoRepetidoDTO> lista = pmS.platosRepetidos(idMenu, dias)
                .stream()
                .map(item -> {
                    PlatoRepetidoDTO dto = new PlatoRepetidoDTO();
                    dto.setFecha((LocalDate) item[0]);
                    dto.setPlato((String) item[1]);
                    dto.setUltimaVez((LocalDate) item[2]);
                    return dto;
                }).toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<List<MenuSemanalDTO>> listar() {
        List<MenuSemanalDTO> lista = msS.list()
                .stream()
                .map(menuSemanal -> modelMapper.map(menuSemanal, MenuSemanalDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<MenuSemanalDTO> buscarId(@PathVariable Long id) {
        MenuSemanal x = msS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal no existe."));
        MenuSemanalDTO responseDTO = modelMapper.map(x, MenuSemanalDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<MenuSemanalDTO>> listarPorEstado(@PathVariable String estado) {
        List<MenuSemanalDTO> lista = msS.listarPorEstado(estado)
                .stream()
                .map(menuSemanal -> modelMapper.map(menuSemanal, MenuSemanalDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }

    @PutMapping
    public ResponseEntity<MenuSemanalDTO> actualizar(@Valid @RequestBody MenuSemanalDTO dto) {
        MenuSemanal existente = msS.listId(dto.getIdMenuSemanal())
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal con id " + dto.getIdMenuSemanal() + " no existe."));

        // Un menú APROBADO solo puede pasar a PUBLICADO; uno PUBLICADO ya no se edita.
        // Para corregirlo, se registra una aprobación DEVUELTO en /api/aprobaciones-menu.
        if ("PUBLICADO".equals(existente.getEstado())
                || ("APROBADO".equals(existente.getEstado()) && !"PUBLICADO".equalsIgnoreCase(dto.getEstado()))) {
            throw new BusinessException("El menú está " + existente.getEstado() + " y no se puede modificar sin autorización. "
                    + "Pide que lo devuelvan (aprobación con estado DEVUELTO).");
        }
        if ("APROBADO".equalsIgnoreCase(dto.getEstado()) && !"APROBADO".equals(existente.getEstado())) {
            throw new BusinessException("Para aprobar el menú registra la aprobación en /api/aprobaciones-menu.");
        }

        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        Users generadoPor = uS.listId(dto.getIdGeneradoPor())
                .orElseThrow(() -> new ResourceNotFoundException("La usuaria con id " + dto.getIdGeneradoPor() + " no existe."));

        existente.setFechaInicio(dto.getFechaInicio());
        existente.setFechaFin(dto.getFechaFin());
        existente.setEstado(dto.getEstado() == null ? null : dto.getEstado().toUpperCase());
        existente.setVersion(dto.getVersion());
        existente.setGeneradoPor(generadoPor);
        existente.setFechaPublicacion(dto.getFechaPublicacion());
        existente.setPublicadoAutomatico(dto.getPublicadoAutomatico());
        if (existente.getEstado() == null) {
            existente.setEstado("BORRADOR");
        }
        if (existente.getVersion() == null) {
            existente.setVersion(1);
        }
        if (existente.getPublicadoAutomatico() == null) {
            existente.setPublicadoAutomatico(false);
        }

        if (msS.existeCruce(existente.getFechaInicio(), existente.getFechaFin(), existente.getIdMenuSemanal())) {
            throw new BusinessException("Ya existe un menú semanal que se cruza con las fechas " + existente.getFechaInicio() + " al " + existente.getFechaFin() + ".");
        }
        if ("PUBLICADO".equals(existente.getEstado()) && pmS.listarPorMenu(existente.getIdMenuSemanal()).isEmpty()) {
            throw new BusinessException("No se puede publicar un menú sin platos asignados.");
        }
        if ("PUBLICADO".equals(existente.getEstado()) && raS.contarPendientesPorMenu(existente.getIdMenuSemanal()) > 0) {
            throw new BusinessException("No se puede publicar: hay restricciones alimentarias sin alternativa registrada.");
        }
        msS.update(existente);
        MenuSemanalDTO responseDTO = modelMapper.map(existente, MenuSemanalDTO.class);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        MenuSemanal x = msS.listId(id)
                .orElseThrow(() -> new ResourceNotFoundException("El menú semanal no existe."));
        if ("APROBADO".equals(x.getEstado()) || "PUBLICADO".equals(x.getEstado())) {
            throw new BusinessException("No se puede eliminar un menú " + x.getEstado() + ".");
        }
        msS.delete(x.getIdMenuSemanal());
        return ResponseEntity.noContent().build();
    }

    // HU-040: buscar menús por mes (yyyy-MM) y/o por plato
    @GetMapping("/buscar")
    public ResponseEntity<List<MenuSemanalDTO>> buscar(@RequestParam(required = false) String mes,
                                                      @RequestParam(required = false) String plato) {
        if (mes != null && !mes.matches("\\d{4}-\\d{2}")) {
            throw new BusinessException("El mes debe tener el formato yyyy-MM, por ejemplo 2026-12.");
        }
        List<MenuSemanalDTO> lista = msS.buscar(mes, plato == null || plato.isBlank() ? null : plato)
                .stream()
                .map(menuSemanal -> modelMapper.map(menuSemanal, MenuSemanalDTO.class))
                .toList();

        return ResponseEntity.ok(lista);
    }
}
