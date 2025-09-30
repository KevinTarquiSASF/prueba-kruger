package com.tarea.api.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tarea.api.entities.RolEntity;
import com.tarea.api.entities.UserEntity;
import com.tarea.api.services.DTOs.UserCreateDto;
import com.tarea.api.services.repositories.RolRepository;
import com.tarea.api.services.repositories.UserRepository;
import com.tarea.api.utils.FuncionesGenerales;
import com.tarea.api.utils.Globales;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.NoResultException;

@Service
@Transactional
public class UserService {
  private final UserRepository usuarioRepository;
  private final RolRepository rolRepository;
  private final FuncionesGenerales fg;
  private final PasswordEncoder passwordEncoder;

  @Autowired
  public UserService(
    UserRepository usuarioRepository,
    RolRepository rolRepository,
    FuncionesGenerales fg,
    @Lazy PasswordEncoder passwordEncoder
  ) {
      this.usuarioRepository = usuarioRepository;
      this.rolRepository = rolRepository;
      this.fg = fg;
      this.passwordEncoder = passwordEncoder;
  }

  public List<UserEntity> listar(String username) {
    if (username != null && !username.isBlank())
      return usuarioRepository.findByUsernameContainingIgnoreCaseAndEstado(username, Globales.ESTADO_ACTIVO);
    return usuarioRepository.findByEstado(Globales.ESTADO_ACTIVO);
  }

  public UserEntity buscarPorId(Long id) {
    return usuarioRepository.findByIdAndEstado(id, Globales.ESTADO_ACTIVO)
        .orElseThrow(() -> new NoResultException("Usuario no encontrado con id: " + id));
  }

  public UserEntity buscarPorUsername(String ussername) {
    return usuarioRepository.findByUsernameAndEstado(ussername, Globales.ESTADO_ACTIVO)
        .orElseThrow(() -> new NoResultException("Usuario no encontrado: " + ussername));
  }

  public UserEntity guardar(UserCreateDto dto) {
    UserEntity entity = new UserEntity();
    fg.merge(entity, dto);
    entity.setPassword(passwordEncoder.encode(dto.getPassword()));
    RolEntity rol = rolRepository.findById(dto.getRolId())
        .orElseThrow(() -> new EntityNotFoundException("Rol no encontrado: " + dto.getRolId()));
    entity.setRol(rol);
    return usuarioRepository.save(entity);
  }

  public Optional<UserEntity> actualizar(UserEntity datos) {
    return usuarioRepository.findById(datos.getId())
        .flatMap(existing -> {
          if (Globales.ESTADO_ANULADO.equals(existing.getEstado()))
            throw new NoResultException("Usuario no encontrado con id: " + datos.getId());

          // Validar y actualizar texto
          existing.setUsername(fg.validText(datos.getUsername(), existing.getUsername()));
          existing.setNombre(fg.validText(datos.getNombre(), existing.getNombre()));
          existing.setApellido(fg.validText(datos.getApellido(), existing.getApellido()));
          existing.setEmail(fg.validText(datos.getEmail(), existing.getEmail()));
          existing.setEstado(fg.validText(datos.getEstado(), existing.getEstado()));

          // Actualizar contraseña si se proporciona
          if (datos.getPassword() != null && !datos.getPassword().isBlank())
            existing.setPassword(passwordEncoder.encode(datos.getPassword()));

          return Optional.of(usuarioRepository.save(existing));
        });
  }

  public UserEntity obtenerUsuario() {
    String currentUsername = SecurityContextHolder.getContext()
        .getAuthentication().getName();
    return buscarPorUsername(currentUsername);
  }

  public boolean esRol(String rol) {
    UserEntity usuario = obtenerUsuario();
    return usuario.getRol().getNombre().equalsIgnoreCase(rol);
  }
}