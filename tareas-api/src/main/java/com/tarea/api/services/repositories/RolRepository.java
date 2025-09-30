package com.tarea.api.services.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.tarea.api.entities.RolEntity;

@Repository
public interface RolRepository extends JpaRepository<RolEntity, Long> {
}