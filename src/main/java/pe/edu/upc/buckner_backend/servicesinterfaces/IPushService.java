package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.SuscripcionPush;
import pe.edu.upc.buckner_backend.entities.Users;

import java.util.List;

// Avisos que suenan en el celular aunque RedBeca esté cerrada
public interface IPushService {
    public String clavePublica();
    public void suscribir(Users usuario, String endpoint, String p256dh, String auth);
    public void darDeBaja(Users usuario, String endpoint);
    public List<SuscripcionPush> list();

    // etiqueta: un aviso nuevo con la misma etiqueta reemplaza al anterior (no se amontonan)
    public void enviar(Users usuario, String titulo, String mensaje, String ruta, String etiqueta);
}
