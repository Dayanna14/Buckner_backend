package pe.edu.upc.buckner_backend.servicesimplements;


import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Plato;
import pe.edu.upc.buckner_backend.exceptions.ResourceNotFoundException;
import pe.edu.upc.buckner_backend.repositories.IPlatoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IPlatoService;

import java.util.List;
import java.util.Optional;

@Service
public class PlatoServiceImplement implements IPlatoService {
    private final IPlatoRepository pR;

    public PlatoServiceImplement(IPlatoRepository pR) {
        this.pR = pR;
    }

    @Override
    public void insert(Plato pl) {
        pR.save(pl);
    }

    @Override
    public List<Plato> list() {
        return pR.findAll();
    }

    @Override
    public void delete(Long id) {
        pR.deleteById(id);
    }

    @Override
    public Optional<Plato> listId(Long id) {
        return pR.findById(id);
    }

    @Override
    public void update(Plato pl) {
        pR.save(pl);
    }

    @Override
    public List<Plato> obtenerPorProteina(String tipoProteina) {
        return pR.findByTipoProteinaIgnoreCase(tipoProteina);
    }

    @Override
    public List<Plato> listarActivos() {
        return pR.findByActivoTrue();
    }

    @Override
    public boolean existeNombre(String nombre, Long idExcluido) {
        return idExcluido == null
                ? pR.existsByNombreIgnoreCase(nombre)
                : pR.existsByNombreIgnoreCaseAndIdPlatoNot(nombre, idExcluido);
    }
}
