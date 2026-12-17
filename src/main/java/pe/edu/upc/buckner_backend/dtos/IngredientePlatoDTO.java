package pe.edu.upc.buckner_backend.dtos;

import java.math.BigDecimal;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class IngredientePlatoDTO {
    private Long idIngrediente;

    @NotNull(message = "La cantidad por persona es obligatoria.")
    @Positive(message = "La cantidad debe ser mayor a cero.")
    private BigDecimal cantidadPorPersona;

    @NotNull(message = "El id del plato es obligatorio.")
    private Long idPlato;

    @NotNull(message = "El id del producto es obligatorio.")
    private Long idProducto;

    // Opcional: si no se envía, se usa la versión VIGENTE del plato
    private Long idVersion;
    private Integer numeroVersion;

    // Campos informativos opcionales al listar
    private String nombreProducto;
    private String unidadProducto;

    public Long getIdIngrediente() {
        return idIngrediente;
    }

    public void setIdIngrediente(Long idIngrediente) {
        this.idIngrediente = idIngrediente;
    }

    public BigDecimal getCantidadPorPersona() {
        return cantidadPorPersona;
    }

    public void setCantidadPorPersona(BigDecimal cantidadPorPersona) {
        this.cantidadPorPersona = cantidadPorPersona;
    }

    public Long getIdPlato() {
        return idPlato;
    }

    public void setIdPlato(Long idPlato) {
        this.idPlato = idPlato;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getUnidadProducto() {
        return unidadProducto;
    }

    public void setUnidadProducto(String unidadProducto) {
        this.unidadProducto = unidadProducto;
    }

    public Long getIdVersion() {
        return idVersion;
    }

    public void setIdVersion(Long idVersion) {
        this.idVersion = idVersion;
    }

    public Integer getNumeroVersion() {
        return numeroVersion;
    }

    public void setNumeroVersion(Integer numeroVersion) {
        this.numeroVersion = numeroVersion;
    }
}
