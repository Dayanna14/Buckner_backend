package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.GrupoLimpieza;
import pe.edu.upc.buckner_backend.repositories.IGrupoLimpiezaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IGrupoLimpiezaService;

import java.util.List;
import java.util.Optional;

@Service
public class GrupoLimpiezaServiceImplement implements IGrupoLimpiezaService {

    private final IGrupoLimpiezaRepository rR;

    public GrupoLimpiezaServiceImplement(IGrupoLimpiezaRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(GrupoLimpieza grupoLimpieza) {
        rR.save(grupoLimpieza);
    }

    @Override
    public List<GrupoLimpieza> list() {
        return rR.findAll();
    }

    @Override
    public void update(GrupoLimpieza grupoLimpieza) {
        rR.save(grupoLimpieza);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<GrupoLimpieza> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<GrupoLimpieza> listarVigentes() {
        return rR.findByFechaFinIsNullOrderByNombreAsc();
    }
}
