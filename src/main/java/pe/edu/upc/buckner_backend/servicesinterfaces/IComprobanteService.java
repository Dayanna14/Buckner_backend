package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Comprobante;

import java.time.LocalDate;
import java.util.List;

public interface IComprobanteService {
    // CRUD
    List<Comprobante> list();
    Comprobante listId(int id);
    Comprobante insert(Comprobante comprobante);
    Comprobante update(Comprobante comprobante);
    void delete(int id);

    // Consultas propias
    boolean existeFactura(String serie, String numero);
    List<Comprobante> vueltosPorRecibir();
    List< Object[]> gastoPorMes(LocalDate inicio, LocalDate fin);
}
