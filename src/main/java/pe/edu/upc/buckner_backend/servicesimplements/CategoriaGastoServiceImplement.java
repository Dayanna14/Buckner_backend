package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.CategoriaGasto;
import pe.edu.upc.buckner_backend.repositories.ICategoriaGastoRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.ICategoriaGastoService;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaGastoServiceImplement implements ICategoriaGastoService {

    private final ICategoriaGastoRepository cgR;

    public CategoriaGastoServiceImplement(ICategoriaGastoRepository cgR) {
        this.cgR = cgR;
    }

    @Override
    public void insert(CategoriaGasto categoriaGasto) {
        cgR.save(categoriaGasto);
    }

    @Override
    public List<CategoriaGasto> list() {
        return cgR.findAll();
    }

    @Override
    public void update(CategoriaGasto categoriaGasto) {
        cgR.save(categoriaGasto);
    }

    @Override
    public void delete(Long id) {
        cgR.deleteById(id);
    }

    @Override
    public Optional<CategoriaGasto> listId(Long id) {
        return cgR.findById(id);
    }

    @Override
    public List<CategoriaGasto> listarActivas() {
        return cgR.findByActivaTrueOrderByOrdenAscNombreAsc();
    }

    @Override
    public boolean existe(String nombre) {
        return cgR.existsByNombreIgnoreCase(nombre);
    }
}
