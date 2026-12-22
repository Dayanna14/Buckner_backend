package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.entities.Notificacion;

import java.util.List;
import java.util.Optional;

public interface INotificacionService {
    public void insert(Notificacion notificacion);
    public List<Notificacion> list();
    public void update(Notificacion notificacion);
    public void delete(Long id);
    public Optional<Notificacion> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<Notificacion> listarNoLeidas(Long idUsuario);

    public boolean existeNotificacion(Long idUsuario, String tipo, Long idEvento);
    public void notificar(Users usuario, String tipo, String mensaje, Long idEvento);
}
