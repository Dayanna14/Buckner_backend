package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Notificacion;
import pe.edu.upc.buckner_backend.repositories.INotificacionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;

import java.util.List;
import java.util.Optional;

@Service
public class NotificacionServiceImplement implements INotificacionService {

    private final INotificacionRepository rR;

    public NotificacionServiceImplement(INotificacionRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(Notificacion notificacion) {
        rR.save(notificacion);
    }

    @Override
    public List<Notificacion> list() {
        return rR.findAll();
    }

    @Override
    public void update(Notificacion notificacion) {
        rR.save(notificacion);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<Notificacion> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<Notificacion> listarNoLeidas(Long idUsuario) {
        return rR.findByUsuario_IdAndLeidaFalseOrderByFechaDesc(idUsuario);
    }
}
