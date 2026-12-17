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
    private final IPlatoRepository plR;

    public PlatoServiceImplement(IPlatoRepository plR) {
        this.plR = plR;
    }

    @Override
    public void insert(Plato pl) {
        plR.save(pl);
    }

    @Override
    public List<Plato> list() {
        return plR.findAll();
    }

    @Override
    public void delete(Long id) {
        plR.deleteById(id);
    }

    @Override
    public Optional<Plato> listId(Long id) {
        return plR.findById(id);
    }

    @Override
    public void update(Plato pl) {
        plR.save(pl);
    }

    @Override
    public List<Plato> obtenerPorProteina(String tipoProteina) {
        return plR.findByTipoProteinaIgnoreCase(tipoProteina);
    }

    @Override
    public List<Plato> listarActivos() {
        return plR.findByActivoTrue();
    }

    @Override
    public boolean existeNombre(String nombre, Long idExcluido) {
        return idExcluido == null
                ? plR.existsByNombreIgnoreCase(nombre)
                : plR.existsByNombreIgnoreCaseAndIdPlatoNot(nombre, idExcluido);
    }
}
