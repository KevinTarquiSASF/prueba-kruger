package com.tarea.api.services.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.tarea.api.entities.TaskEntity;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    List<TaskEntity> findByUsuarioIdAndEstadoOrderByOrdenAsc(Long usuarioId, String estado);

    List<TaskEntity> findByEstadoOrderByIdDesc(String estado);
    
    boolean existsByUsuarioIdAndOrdenAndEstado(Long usuarioId, Integer orden, String estado);

    Optional<TaskEntity> findByIdAndEstado(Long id, String estado);
    
    Optional<TaskEntity> findByIdAndEstadoNot(Long id, String estado);

    Optional<TaskEntity> findByIdAndUsuarioIdAndEstado(Long id, Long usuarioId, String estado);
}