package com.tarea.api.services;

import java.util.Collection;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.tarea.api.entities.UserEntity;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService usuarioService;

    @Autowired
    public CustomUserDetailsService(UserService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("Username extraído del token: " + username);
        UserEntity usuario = usuarioService.buscarPorUsername(username);

        // Aquí debes convertir tu entidad Usuario a UserDetails
        return new org.springframework.security.core.userdetails.User(
                usuario.getUsername(),
                usuario.getPassword(),
                mapearRoles("USER") // Método para convertir roles a GrantedAuthority
        );
    }

    private Collection<? extends GrantedAuthority> mapearRoles(String nombreRol) {
        return List.of(new SimpleGrantedAuthority(nombreRol));
    }
}