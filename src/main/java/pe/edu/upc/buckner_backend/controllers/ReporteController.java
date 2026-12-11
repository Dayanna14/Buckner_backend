package pe.edu.upc.buckner_backend.controllers;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.upc.buckner_backend.dtos.DesacuerdoLimpiezaDTO;
import pe.edu.upc.buckner_backend.dtos.GastoPorMesDTO;
import pe.edu.upc.buckner_backend.servicesinterfaces.IComprobanteService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IEntregaLimpiezaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Reportes para tomar decisiones. Solo los ve la administración.
@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasAuthority('ADMIN')")
public class ReporteController {
    private final IComprobanteService comprobanteService;
    private final IEntregaLimpiezaService entregaLimpiezaService;

    public ReporteController(IComprobanteService comprobanteService, IEntregaLimpiezaService entregaLimpiezaService) {
        this.comprobanteService = comprobanteService;
        this.entregaLimpiezaService = entregaLimpiezaService;
    }

    // Ejemplo: GET /api/reportes/gasto-por-mes?inicio=2026-01-01&fin=2026-12-31
    @GetMapping("/gasto-por-mes")
    public List<GastoPorMesDTO> gastoPorMes(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        List<GastoPorMesDTO> lista = new ArrayList<>();
        for (Object[] fila : comprobanteService.gastoPorMes(inicio, fin)) {
            GastoPorMesDTO dto = new GastoPorMesDTO();
            dto.setMes((String) fila[0]);
            dto.setTipo((String) fila[1]);
            dto.setGasto(new BigDecimal(fila[2].toString()));
            dto.setFacturas(((Number) fila[3]).longValue());
            lista.add(dto);
        }
        return lista;
    }

    // Ejemplo: GET /api/reportes/desacuerdos-limpieza
    @GetMapping("/desacuerdos-limpieza")
    public List<DesacuerdoLimpiezaDTO> desacuerdosLimpieza() {
        List<DesacuerdoLimpiezaDTO> lista = new ArrayList<>();
        for (Object[] fila : entregaLimpiezaService.desacuerdos()) {
            DesacuerdoLimpiezaDTO dto = new DesacuerdoLimpiezaDTO();
            dto.setIdTurno(((Number) fila[0]).intValue());
            dto.setRechazos(((Number) fila[1]).longValue());
            lista.add(dto);
        }
        return lista;
    }
}
