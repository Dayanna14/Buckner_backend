package pe.edu.upc.buckner_backend.dtos;

import java.util.List;

public class LoginResponseDTO {
    private String token;

    private String username;
    private List<String> roles;
    private boolean debeCambiarPassword;

    public LoginResponseDTO(String token, String username, List<String> roles) {
        this(token, username, roles, false);
    }

    public LoginResponseDTO(String token, String username, List<String> roles, boolean debeCambiarPassword) {
        this.token = token;
        this.username = username;
        this.roles = roles;
        this.debeCambiarPassword = debeCambiarPassword;
    }

    public boolean isDebeCambiarPassword() {
        return debeCambiarPassword;
    }

    public String getToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }

    public List<String> getRoles() {
        return roles;
    }
}
