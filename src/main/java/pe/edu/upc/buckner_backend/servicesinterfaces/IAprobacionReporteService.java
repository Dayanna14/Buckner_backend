package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.AprobacionReporte;

import java.util.List;
import java.util.Optional;

public interface IAprobacionReporteService {
    public void insert(AprobacionReporte aprobacionReporte);
    public List<AprobacionReporte> list();
    public void update(AprobacionReporte aprobacionReporte);
    public void delete(Long id);
    public Optional<AprobacionReporte> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<AprobacionReporte> listarPorReporte(Long idReporte);
}
