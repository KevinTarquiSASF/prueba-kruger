package com.tarea.api.web.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.tarea.api.entities.TaskEntity;
import com.tarea.api.services.TaskService;
import com.tarea.api.services.DTOs.TaskCreateDto;
import com.tarea.api.services.DTOs.TaskUpdateDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;
    
    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<TaskEntity> crear(@Valid @RequestBody TaskCreateDto task) {
       return ResponseEntity.ok(taskService.crearTask(task));
    }
    
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> listar(@RequestParam(required = false) Long usuarioId) {
        return ResponseEntity.ok(taskService.listar(usuarioId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<TaskEntity> actualizar(@Valid @RequestBody TaskUpdateDto task, @PathVariable Long id) {
        return ResponseEntity.ok(taskService.actualizarTask(id,task));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    taskService.eliminarTask(id);
    return ResponseEntity.noContent().build();
}
}
