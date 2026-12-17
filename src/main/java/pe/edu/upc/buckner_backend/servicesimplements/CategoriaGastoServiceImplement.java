package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.CategoriaGasto;
import pe.edu.upc.buckner_backend.repositories.ICategoriaGastoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICategoriaGastoService;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaGastoServiceImplement implements ICategoriaGastoService {

    private final ICategoriaGastoRepository rR;

    public CategoriaGastoServiceImplement(ICategoriaGastoRepository rR) {
        this.rR = rR;
    }

    @Override
    public void insert(CategoriaGasto categoriaGasto) {
        rR.save(categoriaGasto);
    }

    @Override
    public List<CategoriaGasto> list() {
        return rR.findAll();
    }

    @Override
    public void update(CategoriaGasto categoriaGasto) {
        rR.save(categoriaGasto);
    }

    @Override
    public void delete(Long id) {
        rR.deleteById(id);
    }

    @Override
    public Optional<CategoriaGasto> listId(Long id) {
        return rR.findById(id);
    }

    @Override
    public List<CategoriaGasto> listarActivas() {
        return rR.findByActivaTrueOrderByNombreAsc();
    }

    @Override
    public boolean existe(String nombre) {
        return rR.existsByNombreIgnoreCase(nombre);
    }
}
