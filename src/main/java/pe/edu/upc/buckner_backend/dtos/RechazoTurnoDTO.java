package pe.edu.upc.buckner_backend.dtos;

// Rechazos de limpieza por turno (frontend: /api/reportes/desacuerdos-limpieza)
public class RechazoTurnoDTO {
    private Long idTurno;
    private Long rechazos;

    public Long getIdTurno() {
        return idTurno;
    }

    public void setIdTurno(Long idTurno) {
        this.idTurno = idTurno;
    }

    public Long getRechazos() {
        return rechazos;
    }

    public void setRechazos(Long rechazos) {
        this.rechazos = rechazos;
    }
}
