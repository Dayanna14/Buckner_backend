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


import java.util.List;


@RestController
@RequestMapping("/login")
public class LoginController {
    private final AuthenticationManager authenticationManager;

    private final JwtTokenService jwtTokenService;
    private final IUsersService uS;

    public LoginController(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService, IUsersService uS) {
        this.uS = uS;

        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );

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
