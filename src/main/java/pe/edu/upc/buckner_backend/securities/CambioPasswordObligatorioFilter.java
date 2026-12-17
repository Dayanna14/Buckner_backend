package pe.edu.upc.buckner_backend.securities;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Mientras la usuaria tenga una contraseña temporal (debeCambiarPassword = true en su token),
// solo puede cambiar su contraseña. Todo lo demás responde 403.
public class CambioPasswordObligatorioFilter extends OncePerRequestFilter {

    public static final String RUTA_CAMBIO = "/api/users/mi-contrasena";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwt
                && Boolean.TRUE.equals(jwt.getToken().getClaimAsBoolean("debeCambiarPassword"))
                && !RUTA_CAMBIO.equals(request.getRequestURI())
                && !"OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"status\":403,\"error\":\"CAMBIO_PASSWORD_REQUERIDO\","
                    + "\"message\":\"Debes cambiar tu contraseña temporal antes de continuar.\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
