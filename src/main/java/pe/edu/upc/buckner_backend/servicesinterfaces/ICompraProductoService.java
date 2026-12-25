package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.dtos.CompraProductoDTO;
import pe.edu.upc.buckner_backend.dtos.PrecioProductoDTO;
import pe.edu.upc.buckner_backend.dtos.ProductoReconocidoDTO;
import pe.edu.upc.buckner_backend.entities.Comprobante;
import pe.edu.upc.buckner_backend.entities.Users;

import java.util.List;

public interface ICompraProductoService {
    // Qué producto es cada renglón, en el mismo orden
    public List<ProductoReconocidoDTO> reconocer(List<CompraProductoDTO> renglones);

    // Sube la despensa, marca la lista, guarda precios y recuerda los nombres. Devuelve cuántos productos subieron
    public int registrar(Comprobante comprobante, List<CompraProductoDTO> renglones, Users quien);

    // El gasto se anuló: lo que subió vuelve a bajar
    public void revertir(Comprobante comprobante, Users quien);

    public List<PrecioProductoDTO> ultimosPrecios();

    // Todos los precios de los últimos seis meses, del más antiguo al más nuevo
    public List<PrecioProductoDTO> historialPrecios();

    public List<Long> yaIngresados(Long idLista);
}
