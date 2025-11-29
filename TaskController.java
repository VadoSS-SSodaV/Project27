package controller;

import entity.Task;
import dto.TaskRequestDto;
import enums.TaskPriority;
import enums.TaskStatus;
import service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CREATE (POST)
    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskRequestDto dto) {
        Task newTask = taskService.createTask(dto);
        return new ResponseEntity<>(newTask, HttpStatus.CREATED);
    }

    // READ ALL / FILTER (GET)
    @GetMapping
    public ResponseEntity<List<Task>> getTasks(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority
    ) {
        List<Task> filteredTasks = taskService.findTasksByFilters(userId, projectId, status, priority);
        return ResponseEntity.ok(filteredTasks);
    }

    // READ BY ID (GET)
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    // UPDATE FULL (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequestDto dto) {
        Task updatedTask = taskService.updateTask(id, dto);
        return ResponseEntity.ok(updatedTask);
    }

    // UPDATE STATUS ONLY (PATCH)
    @PatchMapping("/{id}/status")
    public ResponseEntity<Task> updateStatus(
            @PathVariable Long id,
            @RequestParam TaskStatus newStatus
    ) {
        Task updatedTask = taskService.updateTaskStatus(id, newStatus);
        return ResponseEntity.ok(updatedTask);
    }

    // DELETE (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
