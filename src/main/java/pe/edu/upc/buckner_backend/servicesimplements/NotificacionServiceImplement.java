package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Notificacion;
import pe.edu.upc.buckner_backend.repositories.INotificacionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;

import java.util.List;
import java.util.Optional;

@Service
public class NotificacionServiceImplement implements INotificacionService {

    private final INotificacionRepository nR;

    public NotificacionServiceImplement(INotificacionRepository nR) {
        this.nR = nR;
    }

    @Override
    public void insert(Notificacion notificacion) {
        nR.save(notificacion);
    }

    @Override
    public List<Notificacion> list() {
        return nR.findAll();
    }

    @Override
    public void update(Notificacion notificacion) {
        nR.save(notificacion);
    }

    @Override
    public void delete(Long id) {
        nR.deleteById(id);
    }

    @Override
    public Optional<Notificacion> listId(Long id) {
        return nR.findById(id);
    }

    @Override
    public List<Notificacion> listarNoLeidas(Long idUsuario) {
        return nR.findByUsuario_IdAndLeidaFalseOrderByFechaDesc(idUsuario);
    }
}
