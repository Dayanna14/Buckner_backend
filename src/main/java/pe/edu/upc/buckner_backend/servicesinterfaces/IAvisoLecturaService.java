package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.AvisoLectura;

import java.util.List;
import java.util.Optional;

public interface IAvisoLecturaService {
    // CRUD
    public void insert(AvisoLectura al);
    public List<AvisoLectura> list();
    public void delete(Long id);
    public Optional<AvisoLectura> listId(Long id);
    public void update(AvisoLectura al);
    public List<AvisoLectura> listarPorAviso(Long idAviso);
    public List<AvisoLectura> listarPorUsuario(Long idUsuario);
}