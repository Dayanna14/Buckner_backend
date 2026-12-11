package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.EntregaLimpieza;

import java.util.List;

public interface IEntregaLimpiezaService {
    // CRUD
    List<EntregaLimpieza> list();
    EntregaLimpieza listId(int id);
    EntregaLimpieza insert(EntregaLimpieza entregaLimpieza);
    EntregaLimpieza update(EntregaLimpieza entregaLimpieza);
    void delete(int id);

    // Consultas propias
    List<EntregaLimpieza> porRevisar(Long idReceptora);
    List<EntregaLimpieza> historialDeTurno(int idTurno);
    List< Object[]> desacuerdos();
}
