package com.tarea.api.utils;

import java.util.Date;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.tarea.api.entities.RolEntity;
import com.tarea.api.services.UserService;
import com.tarea.api.services.DTOs.UserCreateDto;
import com.tarea.api.services.repositories.RolRepository;
import com.tarea.api.services.repositories.UserRepository;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner seed(RolRepository rolRepo, UserRepository usuarioRepo, UserService usuarioService) {
        return args -> {
            // 1) Asegurar rol ADMIN
            RolEntity adminRole = rolRepo.findAll().stream()
                    .filter(r -> "ADMIN".equalsIgnoreCase(r.getNombre()))
                    .findFirst()
                    .orElseGet(() -> {
                        RolEntity r = new RolEntity();
                        r.setNombre("ADMIN");
                        r.setEstado(Globales.ESTADO_ACTIVO);
                        r.setFechaEstado(new Date());
                        r.setFechaIngreso(new Date());
                        r.setUsuarioIngreso(1L);
                        return rolRepo.save(r);
                    });

            // 2) Asegurar rol USER
            rolRepo.findAll().stream()
                    .filter(r -> "USER".equalsIgnoreCase(r.getNombre()))
                    .findFirst()
                    .orElseGet(() -> {
                        RolEntity r = new RolEntity();
                        r.setNombre("USER");
                        r.setEstado(Globales.ESTADO_ACTIVO);
                        r.setFechaEstado(new Date());
                        r.setFechaIngreso(new Date());
                        r.setUsuarioIngreso(1L);
                        return rolRepo.save(r);
                    });

            // 3) Asegurar usuario admin
            boolean existeAdminActivo = usuarioRepo
                    .findByUsername("admin")
                    .isPresent();

            if (!existeAdminActivo) {
                UserCreateDto admin = new UserCreateDto();
                admin.setNombre("Administrador");
                admin.setApellido("Sistema");
                admin.setEmail("admin@demo.test");
                admin.setUsername("admin");
                admin.setPassword("admin123");
                admin.setRolId(adminRole.getId());
                usuarioService.guardar(admin);
            }
        };
    }
}
