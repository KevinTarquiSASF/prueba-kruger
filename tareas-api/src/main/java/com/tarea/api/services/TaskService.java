package com.tarea.api.services;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tarea.api.entities.TaskEntity;
import com.tarea.api.entities.UserEntity;
import com.tarea.api.services.DTOs.TaskCreateDto;
import com.tarea.api.services.DTOs.TaskUpdateDto;
import com.tarea.api.services.repositories.TaskRepository;
import com.tarea.api.utils.FuncionesGenerales;
import com.tarea.api.utils.Globales;
import jakarta.persistence.NoResultException;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repo;
    private final UserService usuarioService;
    private final FuncionesGenerales fg;

    @Autowired
    public TaskService(TaskRepository repo, UserService usuarioService, FuncionesGenerales fg) {
        this.repo = repo;
        this.usuarioService = usuarioService;
        this.fg = fg;
    }

    /** 1) Listar ordenado por “orden” */
    public List<TaskEntity> listar(Long usuarioId) {
        if (usuarioService.esRol(Globales.ADMIN_ROL)) {
            if (usuarioId != null) return repo.findByUsuarioIdAndEstadoOrderByOrdenAsc(usuarioId, Globales.ESTADO_ACTIVO);
            return repo.findByEstadoOrderByIdDesc(Globales.ESTADO_ACTIVO);
        } else {
            Long uid = usuarioService.obtenerUsuario().getId();
            return repo.findByUsuarioIdAndEstadoOrderByOrdenAsc(uid, Globales.ESTADO_ACTIVO);
        }
    }

    /** 2) Buscar uno (respetando rol y pertenencia) */
    public TaskEntity buscarPorId(Long id) {
        if (usuarioService.esRol(Globales.ADMIN_ROL)) {
            return repo.findByIdAndEstado(id, Globales.ESTADO_ACTIVO)
            .orElseThrow(() -> new NoResultException("Task no encontrado con id: " + id));
        }
        Long uid = usuarioService.obtenerUsuario().getId();
        return repo.findByIdAndUsuarioIdAndEstado(id, uid, Globales.ESTADO_ACTIVO)
                .orElseThrow(() -> new NoResultException("No autorizado o no existe Task id: " + id));
    }

    public TaskEntity crearTask(TaskCreateDto dto) {
        UserEntity current = usuarioService.obtenerUsuario();

        // Determinar a qué usuario asignar la tarea
        UserEntity targetUser;
        if (usuarioService.esRol(Globales.ADMIN_ROL) && dto.getIdUsuario() != null) {
            // ADMIN puede asignar a cualquier usuario
            targetUser = usuarioService.buscarPorId(dto.getIdUsuario());
        } else {
            // USER solo puede asignarse a sí mismo
            targetUser = current;
        }

        // Validar que el orden no esté ya usado por otra Task activa del usuario destino
        this.validarOrden(targetUser.getId(), dto.getOrden());

        TaskEntity nuevo = new TaskEntity();
        fg.merge(nuevo, dto);
        nuevo.setUsuario(targetUser);

        return repo.save(nuevo);
    }


    public TaskEntity actualizarTask(Long id, TaskUpdateDto dto) {
        if (id == null)
            throw new IllegalArgumentException("El id es obligatorio para actualizar");

        TaskEntity existing;
        
        if (usuarioService.esRol(Globales.ADMIN_ROL)) {
            // ADMIN puede editar cualquiera
            existing = repo.findByIdAndEstado(id, Globales.ESTADO_ACTIVO)
                    .orElseThrow(() -> new NoResultException("Task no encontrado con id: " + id));
        } else {
            // USER: solo si es suyo
            Long uid = usuarioService.obtenerUsuario().getId();
            existing = repo.findByIdAndUsuarioIdAndEstado(id, uid, Globales.ESTADO_ACTIVO)
                    .orElseThrow(() -> new NoResultException("No autorizado o no existe Task id: " + id));
        }

        // Si cambia el orden, valida unicidad contra el dueño de la task (ojo: ADMIN puede editar task de otro usuario)
        if (dto.getOrden() != null && !dto.getOrden().equals(existing.getOrden())) {
            Long propietarioId = existing.getUsuario().getId();
            validarOrden(propietarioId, dto.getOrden());
        }

        fg.merge(existing, dto);
        return repo.save(existing);
    }

    public void eliminarTask(Long id) {
        if (id == null)
            throw new IllegalArgumentException("El id es obligatorio para eliminar");

        // Buscar la entidad a eliminar (del usuario actual y activa)
        TaskEntity existing = this.buscarPorId(id);

        existing.setEstado(Globales.ESTADO_ANULADO);
        repo.save(existing);
    }

    private void validarOrden(Long id, int orden) {
        boolean existsConflict = repo.existsByUsuarioIdAndOrdenAndEstado(id, orden, Globales.ESTADO_ACTIVO);
        if (existsConflict) throw new DataIntegrityViolationException("Ya existe una Task con orden: " + orden);
    }
}
