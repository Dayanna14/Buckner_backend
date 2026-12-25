package pe.edu.upc.buckner_backend.dtos;

// Algo que la administración debe mirar antes de cerrar el mes
public class AvisoGastoDTO {
    private String tipo; // RECIBO_FALTA, OTRO_NOMBRE, FOTO_PEDIDA, SIN_COMPROBANTE
    private String titulo;
    private String detalle;
    private Long idGasto;
    private Long idComprobante;
    private Long numero;

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public Long getIdGasto() {
        return idGasto;
    }

    public void setIdGasto(Long idGasto) {
        this.idGasto = idGasto;
    }

    public Long getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(Long idComprobante) {
        this.idComprobante = idComprobante;
    }

    public Long getNumero() {
        return numero;
    }

    public void setNumero(Long numero) {
        this.numero = numero;
    }
}
