package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.dtos.GastoRegistradoDTO;
import pe.edu.upc.buckner_backend.dtos.RegistroGastoDTO;
import pe.edu.upc.buckner_backend.entities.Users;

public interface IRegistroGastoService {
    // Crea el comprobante y su gasto a la vez; si algo falla, no queda ninguno
    public GastoRegistradoDTO registrar(RegistroGastoDTO dto, Users quienCompro);
}
