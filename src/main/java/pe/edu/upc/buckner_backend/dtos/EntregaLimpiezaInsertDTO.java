package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class EntregaLimpiezaInsertDTO {
    private int idEntrega;
    @NotNull(message = "El id de turno es obligatorio")
    private Integer turnoIdTurno;
    @NotNull(message = "El id de receptora es obligatorio")
    private Long receptoraId;
    @NotNull(message = "El campo intento es obligatorio")
    private Integer intento;
    @NotBlank(message = "El campo estado es obligatorio")
    @Size(max = 20, message = "El campo estado no puede tener más de 20 caracteres")
    private String estado;
    @Size(max = 300, message = "El campo foto url no puede tener más de 300 caracteres")
    private String fotoUrl;
    @NotNull(message = "El campo fecha es obligatorio")
    private LocalDateTime fecha;
    private LocalDateTime fechaRevision;
    @Size(max = 200, message = "El campo comentario no puede tener más de 200 caracteres")
    private String comentario;
    private Long adminResolvioId;

    public EntregaLimpiezaInsertDTO() {
    }

    public int getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(int idEntrega) {
        this.idEntrega = idEntrega;
    }

    public Integer getTurnoIdTurno() {
        return turnoIdTurno;
    }

    public void setTurnoIdTurno(Integer turnoIdTurno) {
        this.turnoIdTurno = turnoIdTurno;
    }

    public Long getReceptoraId() {
        return receptoraId;
    }

    public void setReceptoraId(Long receptoraId) {
        this.receptoraId = receptoraId;
    }

    public Integer getIntento() {
        return intento;
    }

    public void setIntento(Integer intento) {
        this.intento = intento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Long getAdminResolvioId() {
        return adminResolvioId;
    }

    public void setAdminResolvioId(Long adminResolvioId) {
        this.adminResolvioId = adminResolvioId;
    }
}
