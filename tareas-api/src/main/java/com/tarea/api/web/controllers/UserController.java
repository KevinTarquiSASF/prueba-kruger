package com.tarea.api.web.controllers;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.tarea.api.entities.UserEntity;
import com.tarea.api.services.UserService;

@RestController
@RequestMapping("/usuario")
public class UserController {

   private final UserService usuarioService;

   @Autowired
   public UserController(UserService usuarioService) {
      this.usuarioService = usuarioService;
   }

   @GetMapping
   @PreAuthorize("hasRole('ADMIN')")
   public ResponseEntity<List<UserEntity>> listar(
         @RequestParam(required = false) String username) {

      List<UserEntity> usuarios = usuarioService.listar(username);
      return ResponseEntity.ok(usuarios);
   }

   @GetMapping("/{id}")
   @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
   public ResponseEntity<UserEntity> obtenerPorId(@PathVariable Long id) {
      return ResponseEntity.ok(usuarioService.buscarPorId(id));
   }

   @PutMapping
   @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
   public ResponseEntity<UserEntity> actualizar(
         @RequestBody UserEntity datos) {
      return usuarioService.actualizar(datos)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
   }
}
