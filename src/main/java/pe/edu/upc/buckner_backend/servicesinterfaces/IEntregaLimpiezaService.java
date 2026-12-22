package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDateTime;
import java.time.LocalDate;
import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;

import java.util.List;
import java.util.Optional;

public interface IEntregaLimpiezaService {
    // CRUD
    public void insert(EntregaLimpieza entrega);
    public List<EntregaLimpieza> list();
    public void delete(Long id);
    public Optional<EntregaLimpieza> listId(Long id);
    public void update(EntregaLimpieza entrega);

    // Métodos personalizados y reporte
    public List<EntregaLimpieza> listarPorTurno(Long idTurno);
    public List<EntregaLimpieza> listarPorEstadoRevision(String estadoRevision);
    public List<EntregaLimpieza> listarPorUsuario(Long idUsuario);
    public List<Object[]> contarEntregasPorZona();

    public List<Object[]> listarAtrasadas();

    public List<Object[]> contarRechazosPorTurno();

    public List<Object[]> contarRechazosPorArea();

    public List<EntregaLimpieza> listarCorreccionesPorVencer(LocalDateTime desde, LocalDateTime hasta);
    public List<EntregaLimpieza> listarCorreccionesVencidas(LocalDateTime fecha);
}
