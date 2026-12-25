package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.Proveedor;

import java.util.List;
import java.util.Optional;

public interface IProveedorService {
    public void insert(Proveedor proveedor);
    public List<Proveedor> list();
    public void update(Proveedor proveedor);
    public Optional<Proveedor> listId(Long id);

    // Métodos personalizados de RedBeca
    public Optional<Proveedor> buscarPorRuc(String ruc);

    // Devuelve la tienda de ese RUC; si es nueva, la guarda. Si ya tenía nombre, lo conserva
    public Proveedor obtenerOCrear(String ruc, String razonSocial);
}
