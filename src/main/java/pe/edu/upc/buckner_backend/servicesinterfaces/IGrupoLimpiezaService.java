package pe.edu.upc.buckner_backend.servicesinterfaces;

import java.time.LocalDate;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;

import java.util.List;
import java.util.Optional;

public interface IGrupoLimpiezaService {
    public void insert(GrupoLimpieza grupoLimpieza);
    public List<GrupoLimpieza> list();
    public void update(GrupoLimpieza grupoLimpieza);
    public void delete(Long id);
    public Optional<GrupoLimpieza> listId(Long id);

    // Métodos personalizados de RedBeca
    public List<GrupoLimpieza> listarVigentes();

    public List<GrupoLimpieza> vigentesEn(LocalDate fecha);
}
