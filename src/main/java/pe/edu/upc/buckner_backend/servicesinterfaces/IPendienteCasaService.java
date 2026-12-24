package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.PendienteCasa;
import pe.edu.upc.buckner_backend.entities.RespuestaPendiente;
import pe.edu.upc.buckner_backend.entities.Users;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IPendienteCasaService {
    public void insert(PendienteCasa pendiente);
    public List<PendienteCasa> list();
    public Optional<PendienteCasa> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<PendienteCasa> listarAbiertos();
    public List<PendienteCasa> listarPorResponder(Long idUsuario);
    public List<RespuestaPendiente> listarRespuestas(Long idPendiente);
    public void marcarVisto(PendienteCasa pendiente, Users usuaria);
    public void responder(PendienteCasa pendiente, Users usuaria, String respuesta);
    public void resolver(PendienteCasa pendiente, Users usuaria);

    // Insiste a quien no respondió o no resolvió; devuelve cuántos recordatorios mandó
    public int recordar(LocalDateTime ahora);
}
