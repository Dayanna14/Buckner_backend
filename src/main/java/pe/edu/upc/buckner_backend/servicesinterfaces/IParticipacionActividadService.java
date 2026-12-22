package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ParticipacionActividad;

import java.util.List;
import java.util.Optional;

public interface IParticipacionActividadService {
    public void insert(ParticipacionActividad participacion);
    public List<ParticipacionActividad> list();
    public void update(ParticipacionActividad participacion);
    public void delete(Long id);
    public Optional<ParticipacionActividad> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<ParticipacionActividad> listarPorUsuario(Long idUsuario);
    public List<ParticipacionActividad> listarActivasPorActividad(String tipoActividad);
    public boolean existeActividadEnUsuario(Long idUsuario, String tipoActividad);

    public boolean participaActiva(Long idUsuario, String tipoActividad);
}
