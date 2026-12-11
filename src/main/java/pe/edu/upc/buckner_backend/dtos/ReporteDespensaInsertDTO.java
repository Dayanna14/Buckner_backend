package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class ReporteDespensaInsertDTO {
    private int idReporte;
    @NotNull(message = "El id de producto es obligatorio")
    private Integer productoIdProducto;
    @NotNull(message = "El id de usuario es obligatorio")
    private Long usuarioId;
    @NotBlank(message = "El campo tipo es obligatorio")
    @Size(max = 15, message = "El campo tipo no puede tener más de 15 caracteres")
    private String tipo;
    @NotNull(message = "El campo fecha es obligatorio")
    private LocalDate fecha;

    public ReporteDespensaInsertDTO() {
    }

    public int getIdReporte() {
        return idReporte;
    }

    public void setIdReporte(int idReporte) {
        this.idReporte = idReporte;
    }

    public Integer getProductoIdProducto() {
        return productoIdProducto;
    }

    public void setProductoIdProducto(Integer productoIdProducto) {
        this.productoIdProducto = productoIdProducto;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}
