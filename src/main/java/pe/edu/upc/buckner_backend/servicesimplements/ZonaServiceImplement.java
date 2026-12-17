package pe.edu.upc.buckner_backend.servicesimplements;

import org.springframework.stereotype.Service;
import pe.edu.upc.buckner_backend.entities.Zona;
import pe.edu.upc.buckner_backend.repositories.IZonaRepository;
import pe.edu.upc.buckner_backend.servicesinterfaces.IZonaService;


import java.util.List;
import java.util.Optional;

@Service
public class ZonaServiceImplement implements IZonaService {
    private final IZonaRepository zR;

    public ZonaServiceImplement(IZonaRepository zR) {
        this.zR = zR;
    }

    @Override
    public void insert(Zona zona) {
        zR.save(zona);
    }

    @Override
    public List<Zona> list() {
        return zR.findAll();
    }

    @Override
    public void delete(Long id) {
        zR.deleteById(id);
    }

    @Override
    public Optional<Zona> listId(Long id) {
        return zR.findById(id);
    }

    @Override
    public void update(Zona zona) {
        zR.save(zona);
    }

    @Override
    public List<Zona> listarActivas() {
        return zR.findByActivaTrueOrderByNombreAsc();
    }

    @Override
    public List<Zona> obtenerPorFrecuencia(String frecuencia) {
        return zR.findByFrecuenciaIgnoreCase(frecuencia);
    }

    @Override
    public boolean existeNombre(String nombre) {
        return zR.existsByNombreIgnoreCase(nombre);
    }
}