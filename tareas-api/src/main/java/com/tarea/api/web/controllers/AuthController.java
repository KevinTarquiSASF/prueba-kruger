package com.tarea.api.web.controllers;

import java.net.URI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;
import com.tarea.api.entities.UserEntity;
import com.tarea.api.services.JwtService;
import com.tarea.api.services.UserService;
import com.tarea.api.services.DTOs.JwtResponse;
import com.tarea.api.services.DTOs.LoginRequest;
import com.tarea.api.services.DTOs.UserCreateDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService usuarioService;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
            UserService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

     @PostMapping("/register")
     public ResponseEntity<UserEntity> crear(@Valid @RequestBody UserCreateDto dto) {
         UserEntity creado = usuarioService.guardar(dto);
         URI uri = URI.create("/usuarios/" + creado.getId());
         return ResponseEntity.created(uri).body(creado);
     }
   
    @PostMapping("/login")
    public JwtResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(),
                        request.getPassword()));
        User user = (User) authentication.getPrincipal();
        UserEntity usuario = usuarioService.buscarPorUsername(user.getUsername());
        String token = jwtService.generateToken(user, usuario);
        return new JwtResponse(token);
    }
}
