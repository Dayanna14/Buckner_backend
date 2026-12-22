package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.ParticipacionActividad;
import pe.edu.upc.buckner_backend.repositories.IParticipacionActividadRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IParticipacionActividadService;

import java.util.List;
import java.util.Optional;
@Service
public class ParticipacionActividadServiceImplement implements IParticipacionActividadService {

    private final IParticipacionActividadRepository paR;

    public ParticipacionActividadServiceImplement(IParticipacionActividadRepository paR) {
        this.paR = paR;
    }

    @Override
    public void insert(ParticipacionActividad participacion) {
        paR.save(participacion);
    }

    @Override
    public List<ParticipacionActividad> list() {
        return paR.findAll();
    }

    @Override
    public void update(ParticipacionActividad participacion) {
        paR.save(participacion);
    }

    @Override
    public void delete(Long id) {
        paR.deleteById(id);
    }

    @Override
    public Optional<ParticipacionActividad> listId(Long id) {
        return paR.findById(id);
    }

    @Override
    public List<ParticipacionActividad> listarPorUsuario(Long idUsuario) {
        return paR.findByUser_Id(idUsuario);
    }

    @Override
    public List<ParticipacionActividad> listarActivasPorActividad(String tipoActividad) {
        return paR.findByTipoActividadIgnoreCaseAndActivaTrueAndUser_EnabledTrue(tipoActividad);
    }

    @Override
    public boolean existeActividadEnUsuario(Long idUsuario, String tipoActividad) {
        return paR.existsByUser_IdAndTipoActividadIgnoreCase(idUsuario, tipoActividad);
    }

    @Override
    public boolean participaActiva(Long idUsuario, String tipoActividad) {
        return paR.existsByUser_IdAndTipoActividadIgnoreCaseAndActivaTrue(idUsuario, tipoActividad);
    }
}
