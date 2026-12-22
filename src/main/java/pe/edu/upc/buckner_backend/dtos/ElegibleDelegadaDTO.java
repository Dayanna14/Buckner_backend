package pe.edu.upc.buckner_backend.dtos;

// Beneficiaria que puede ser delegada y cuántas veces ya lo fue (HU-009 / HU-099)
public class ElegibleDelegadaDTO {
    private Long idUsuario;
    private String apodo;
    private int vecesDelegada;
    private boolean prioritaria; // todavía no ejerció en la ronda actual

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getApodo() {
        return apodo;
    }

    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    public int getVecesDelegada() {
        return vecesDelegada;
    }

    public void setVecesDelegada(int vecesDelegada) {
        this.vecesDelegada = vecesDelegada;
    }

    public boolean isPrioritaria() {
        return prioritaria;
    }

    public void setPrioritaria(boolean prioritaria) {
        this.prioritaria = prioritaria;
    }
}
