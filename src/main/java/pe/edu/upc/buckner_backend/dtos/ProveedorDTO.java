package pe.edu.upc.buckner_backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProveedorDTO {
    private Long idProveedor;

    @NotBlank(message = "El RUC es obligatorio.")
    private String ruc;

    @NotBlank(message = "El nombre de la tienda es obligatorio.")
    @Size(max = 150, message = "El nombre de la tienda no puede superar 150 caracteres.")
    private String razonSocial;

    public Long getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Long idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }
}
