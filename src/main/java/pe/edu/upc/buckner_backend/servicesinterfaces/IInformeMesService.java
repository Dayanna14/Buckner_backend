package pe.edu.upc.buckner_backend.servicesinterfaces;

import pe.edu.upc.buckner_backend.dtos.InformeMesDTO;
import pe.edu.upc.buckner_backend.entities.PeriodoEconomico;
import pe.edu.upc.buckner_backend.dtos.PeriodoEconomicoDTO;
import pe.edu.upc.buckner_backend.entities.Users;

public interface IInformeMesService {
    // El dinero del mes con sus cálculos: saldo = recibido - gastos - comisión
    public PeriodoEconomicoDTO conCalculos(PeriodoEconomico periodo);

    public InformeMesDTO armar(String mes);

    // Con avisos pendientes pide confirmación (aunConAvisos)
    public InformeMesDTO cerrar(String mes, boolean aunConAvisos, Users quien);

    public InformeMesDTO reabrir(String mes);

    // Un número del talonario que se malogró
    public void anularRecibo(Long numero, Users quien);
}
