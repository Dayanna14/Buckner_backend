package pe.edu.upc.buckner_backend.dtos;

// Lo que se le muestra a quien subió el comprobante: qué código escribir en la hoja y qué más se actualizó
public class GastoRegistradoDTO {
    private Long idComprobante;
    private Long idGasto;
    private String grupo;
    private String codigo;
    private Boolean facturaCorrecta;
    private Boolean turnoCerrado;
    private Integer productosEnDespensa;

    public Long getIdComprobante() {
        return idComprobante;
    }

    public void setIdComprobante(Long idComprobante) {
        this.idComprobante = idComprobante;
    }

    public Long getIdGasto() {
        return idGasto;
    }

    public void setIdGasto(Long idGasto) {
        this.idGasto = idGasto;
    }

    public String getGrupo() {
        return grupo;
    }

    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Boolean getFacturaCorrecta() {
        return facturaCorrecta;
    }

    public void setFacturaCorrecta(Boolean facturaCorrecta) {
        this.facturaCorrecta = facturaCorrecta;
    }

    public Boolean getTurnoCerrado() {
        return turnoCerrado;
    }

    public void setTurnoCerrado(Boolean turnoCerrado) {
        this.turnoCerrado = turnoCerrado;
    }

    public Integer getProductosEnDespensa() {
        return productosEnDespensa;
    }

    public void setProductosEnDespensa(Integer productosEnDespensa) {
        this.productosEnDespensa = productosEnDespensa;
    }
}
