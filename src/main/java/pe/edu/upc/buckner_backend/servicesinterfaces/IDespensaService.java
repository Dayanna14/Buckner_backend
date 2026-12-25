package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.entities.ListaCompra;
import pe.edu.upc.buckner_backend.entities.Producto;
import pe.edu.upc.buckner_backend.entities.Users;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// La despensa se mueve sola: con las compras, al cocinar y cuando avisan que algo se acabó
public interface IDespensaService {
    // Cambia el stock y deja escrito por qué. AJUSTE: la cantidad pasa a ser el stock
    public void mover(Producto producto, String tipo, BigDecimal cantidad, Users quien, String nota);

    // Baja los ingredientes de los platos de ese día, para todas las chicas. Devuelve los platos descontados
    public List<String> descontarCocina(LocalDate fecha, Users quien);

    // El producto se acabó: queda en cero y entra a la lista que le toca (Makro o la de la semana)
    public void seAcabo(Producto producto, Users quien);

    // Pide un producto en la próxima compra de Makro
    public void pedirEnMakro(Producto producto, BigDecimal cantidad, Users quien);

    // La lista de Makro: lo que se gasta en un mes menos lo que todavía queda
    public ListaCompra armarMakro(Users quien);
}
