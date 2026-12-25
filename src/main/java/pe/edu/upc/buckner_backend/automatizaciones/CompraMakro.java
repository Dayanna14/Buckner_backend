package pe.edu.upc.buckner_backend.automatizaciones;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Users;
import pe.edu.upc.buckner_backend.servicesinterfaces.IDespensaService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IItemListaCompraService;
import pe.edu.upc.buckner_backend.servicesinterfaces.INotificacionService;
import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import java.util.List;

// La compra grande del mes: a Makro se va la primera semana o cuando llega el dinero
@Component
public class CompraMakro {
    private final IDespensaService dS;
    private final IItemListaCompraService ilcS;
    private final IUsersService uS;
    private final INotificacionService nS;

    public CompraMakro(IDespensaService dS, IItemListaCompraService ilcS, IUsersService uS, INotificacionService nS) {
        this.dS = dS;
        this.ilcS = ilcS;
        this.uS = uS;
        this.nS = nS;
    }

    // El 28 de cada mes a las 9 a. m.: la lista queda armada unos días antes de ir
    @Scheduled(cron = "0 0 9 28 * *", zone = "America/Lima")
    @Transactional
    public void armarLista() {
        List<Users> administradoras = uS.buscarPorRolYEstado("ADMIN", true);
        if (administradoras.isEmpty()) {
            return;
        }
        ListaCompra lista = dS.armarMakro(administradoras.get(0));
        int n = ilcS.listarPorLista(lista.getIdLista()).size();
        for (Users u : administradoras) {
            nS.notificar(u, "COMPRA", "La lista de Makro ya está armada con " + n + (n == 1 ? " producto" : " productos")
                    + ". Mírala antes de ir y ajusta lo que haga falta.", lista.getIdLista());
        }
    }
}
