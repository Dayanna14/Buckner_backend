package pe.edu.upc.buckner_backend.controllers;

import pe.edu.upc.buckner_backend.servicesinterfaces.IUsersService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upc.buckner_backend.dtos.LoginRequestDTO;
import pe.edu.upc.buckner_backend.dtos.LoginResponseDTO;
import pe.edu.upc.buckner_backend.securities.JwtTokenService;
import pe.edu.upc.buckner_backend.securities.LimiteIntentosLogin;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.AuthenticationException;


import java.util.List;


@RestController
@RequestMapping("/login")
public class LoginController {
    private final AuthenticationManager authenticationManager;

    private final JwtTokenService jwtTokenService;
    private final IUsersService uS;
    private final LimiteIntentosLogin limite;

    public LoginController(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService, IUsersService uS, LimiteIntentosLogin limite) {
        this.uS = uS;
        this.limite = limite;

        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO request, HttpServletRequest http) {

        // Render agrega la IP real al final de X-Forwarded-For (lo de antes lo puede inventar quien llama)
        String reenviada = http.getHeader("X-Forwarded-For");
        String[] ips = reenviada == null ? new String[0] : reenviada.split(",");
        String ip = ips.length > 0 && !ips[ips.length - 1].isBlank() ? ips[ips.length - 1].trim() : http.getRemoteAddr();
        limite.revisar(request.getUsername(), ip);

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (AuthenticationException ex) {
            limite.fallo(request.getUsername(), ip);
            throw ex;
        }
        limite.exito(request.getUsername());

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        boolean debeCambiar = uS.buscarPorUsername(userDetails.getUsername())
                .map(u -> Boolean.TRUE.equals(u.getDebeCambiarPassword()))
                .orElse(false);
        String token =
                jwtTokenService.generateToken(userDetails, debeCambiar);
        // Obtener TODOS los roles del usuario
        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return ResponseEntity.ok(
                new LoginResponseDTO(
                        token,
                        userDetails.getUsername(),
                        roles,
                        debeCambiar
                )
        );
    }
}
