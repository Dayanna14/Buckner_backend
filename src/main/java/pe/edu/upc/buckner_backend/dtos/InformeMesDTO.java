package pe.edu.upc.buckner_backend.dtos;

import java.util.List;

// Todo lo de un mes: el dinero, los gastos en el orden del informe y lo que falta revisar
public class InformeMesDTO {
    private PeriodoEconomicoDTO periodo;
    private List<FilaInformeDTO> filas;
    private List<AvisoGastoDTO> avisos;

    public PeriodoEconomicoDTO getPeriodo() {
        return periodo;
    }

    public void setPeriodo(PeriodoEconomicoDTO periodo) {
        this.periodo = periodo;
    }

    public List<FilaInformeDTO> getFilas() {
        return filas;
    }

    public void setFilas(List<FilaInformeDTO> filas) {
        this.filas = filas;
    }

    public List<AvisoGastoDTO> getAvisos() {
        return avisos;
    }

    public void setAvisos(List<AvisoGastoDTO> avisos) {
        this.avisos = avisos;
    }
}
