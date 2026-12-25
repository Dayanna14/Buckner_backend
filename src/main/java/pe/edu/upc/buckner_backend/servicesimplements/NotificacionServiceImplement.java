package pe.edu.upc.buckner_backend.servicesimplements;

import java.time.LocalDateTime;
import java.time.LocalTime;
import pe.edu.upc.buckner_backend.automatizaciones.AutomatizacionesRedBeca;
import pe.edu.upc.buckner_backend.automatizaciones.RecordatoriosCelular;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPushService;
import pe.edu.upc.buckner_backend.entities.Users;
import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Notificacion;
import pe.edu.upc.buckner_backend.repositories.INotificacionRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;

import java.util.List;
import java.util.Optional;

@Service
public class NotificacionServiceImplement implements INotificacionService {

    private final INotificacionRepository nR;
    private final IPushService pushS;

    public NotificacionServiceImplement(INotificacionRepository nR, IPushService pushS) {
        this.nR = nR;
        this.pushS = pushS;
    }

    @Override
    public void insert(Notificacion notificacion) {
        nR.save(notificacion);
        alCelular(notificacion);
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

    @Override
    public boolean existeNotificacion(Long idUsuario, String tipo, Long idEvento) {
        return nR.existsByUsuario_IdAndTipoAndIdEvento(idUsuario, tipo, idEvento);
    }

    @Override
    public void notificar(Users usuario, String tipo, String mensaje, Long idEvento) {
        Notificacion n = new Notificacion();
        n.setUsuario(usuario);
        n.setTipo(tipo);
        n.setMensaje(mensaje.length() > 500 ? mensaje.substring(0, 497) + "..." : mensaje);
        n.setFecha(LocalDateTime.now(AutomatizacionesRedBeca.LIMA));
        n.setLeida(false);
        n.setIdEvento(idEvento);
        nR.save(n);
        alCelular(n);
    }

    // Toda notificación suena también en el celular, menos de noche (lo de la noche va en el resumen de las 8 a. m.)
    private void alCelular(Notificacion n) {
        if (Boolean.TRUE.equals(n.getLeida()) || RecordatoriosCelular.esDeNoche(LocalTime.now(AutomatizacionesRedBeca.LIMA))) {
            return;
        }
        String mensaje = n.getMensaje().replaceFirst("^\\[[A-Z_]+]\\s*", ""); // «[OTRA] texto» → «texto»
        pushS.enviar(n.getUsuario(), titulo(n.getTipo()), mensaje, ruta(n.getTipo()),
                "noti-" + n.getTipo() + "-" + (n.getIdEvento() != null ? n.getIdEvento() : n.getIdNotificacion()));
    }

    private String titulo(String tipo) {
        return switch (tipo) {
            case "TURNO", "RECORDATORIO" -> "Tu turno";
            case "ENTREGA", "RECORDATORIO_CORRECCION" -> "Tu limpieza";
            case "MENU" -> "Menú de la semana";
            case "BOLETA" -> "Falta una foto";
            case "RESTRICCION" -> "Restricción de comida";
            case "COMPRA", "DESPENSA" -> "Compras de la casa";
            case "INFORME" -> "Informe del mes";
            case "AVISO" -> "Aviso de la casa";
            case "PEDIDO" -> "Te pidieron ayuda";
            case "RESPUESTA" -> "Te respondieron";
            case "PENDIENTE", "COCINA_PENDIENTE" -> "Pendiente de la casa";
            default -> "RedBeca";
        };
    }

    private String ruta(String tipo) {
        return switch (tipo) {
            case "TURNO", "RECORDATORIO" -> "/limpieza/mis-turnos";
            case "ENTREGA", "RECORDATORIO_CORRECCION" -> "/limpieza/mi-limpieza";
            case "MENU" -> "/cocina/menu";
            case "BOLETA" -> "/facturas/subir";
            case "RESTRICCION" -> "/cocina/armar";
            case "COMPRA", "DESPENSA" -> "/compras";
            case "INFORME" -> "/gastos/cerrar";
            case "PENDIENTE" -> "/pendientes";
            case "PEDIDO" -> "/avisos/listar";
            default -> "/avisos";
        };
    }
}
