package com.tarea.api.web.Configuracion;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.tarea.api.entities.UserEntity;
import com.tarea.api.services.JwtService;
import com.tarea.api.services.repositories.UserRepository;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository usuarioRepository;

    public JwtFilter(JwtService jwtService, UserRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String jwt = null, sub = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                sub = jwtService.extractUsername(jwt); // aquí sub == ID en texto
            } catch (Exception e) {
                logger.error("Token inválido: " + e.getMessage());
            }
        }

        if (sub != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            Long userId = Long.parseLong(sub);
            UserEntity usuario = usuarioRepository
                    .findByIdAndEstado(userId, "A")
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + userId));

            if (jwtService.validarToken(jwt)) {
                var authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre().toUpperCase()));
                var auth = new UsernamePasswordAuthenticationToken(
                        usuario.getUsername(), null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        filterChain.doFilter(request, response);
    }
}
