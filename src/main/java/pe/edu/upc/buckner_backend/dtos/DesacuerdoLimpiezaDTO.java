package pe.edu.upc.buckner_backend.dtos;

// Reporte: turnos de limpieza que fueron rechazados 2 veces o más
public class DesacuerdoLimpiezaDTO {
    private int idTurno;
    private Long rechazos;

    public DesacuerdoLimpiezaDTO() {
    }

    public int getIdTurno() {
        return idTurno;
    }

    public void setIdTurno(int idTurno) {
        this.idTurno = idTurno;
    }

    public Long getRechazos() {
        return rechazos;
    }

    public void setRechazos(Long rechazos) {
        this.rechazos = rechazos;
    }
}
