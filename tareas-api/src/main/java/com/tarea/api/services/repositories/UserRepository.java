package com.tarea.api.services.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tarea.api.entities.UserEntity;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByIdAndEstado(Long id, String estado);

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByUsernameAndEstado(String username, String estado);

    List<UserEntity> findByEstado(String estado);

    List<UserEntity> findByUsernameContainingIgnoreCaseAndEstado(String username, String estado);
}