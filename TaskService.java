package service;

import entity.*;
import dto.TaskRequestDto;
import enums.TaskStatus;
import enums.TaskPriority;
import repository.TaskRepository;
import repository.UserRepository;
import repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    // --- ПРИВАТНИЙ МЕТОД ДЛЯ АВТО-ПЕРЕХОДУ СТАТУСУ ---
    private Task checkAutoStatusTransition(Task task, TaskRequestDto dto) {
        // Правило: if priority=HIGH and dueDate today => IN_REVIEW
        if (dto.priority() == TaskPriority.HIGH && dto.dueDate().isEqual(LocalDate.now())) {
            // Застосовуємо перехід, якщо статус не є кінцевим DONE
            if (task.getStatus() != TaskStatus.DONE) {
                task.setStatus(TaskStatus.IN_REVIEW);
            }
        }
        return task;
    }

    @Transactional
    public Task createTask(TaskRequestDto dto) {
        // БІЗНЕС-ПРАВИЛО: Перевірка існування користувача/проєкту
        User assignedUser = userRepository.findById(dto.assignedUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found with ID: " + dto.assignedUserId()));

        Project project = projectRepository.findById(dto.projectId())
                .orElseThrow(() -> new NoSuchElementException("Project not found with ID: " + dto.projectId()));

        Task task = new Task();
        task.setTitle(dto.title());
        task.setDescription(dto.description());
        task.setPriority(dto.priority());
        task.setDueDate(dto.dueDate());
        task.setAssignedUser(assignedUser);
        task.setProject(project);

        // Автоматичний перехід статусу
        task = checkAutoStatusTransition(task, dto);

        return taskRepository.save(task);
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found with ID: " + id));
    }

    public List<Task> findTasksByFilters(Long userId, Long projectId, TaskStatus status, TaskPriority priority) {
        return taskRepository.findTasksByFilters(userId, projectId, status, priority);
    }

    @Transactional
    public Task updateTask(Long id, TaskRequestDto dto) {
        Task task = getTaskById(id);

        // БІЗНЕС-ПРАВИЛО: Перевірка існування користувача/проєкту
        User assignedUser = userRepository.findById(dto.assignedUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found with ID: " + dto.assignedUserId()));

        Project project = projectRepository.findById(dto.projectId())
                .orElseThrow(() -> new NoSuchElementException("Project not found with ID: " + dto.projectId()));

        task.setTitle(dto.title());
        task.setDescription(dto.description());
        task.setPriority(dto.priority());
        task.setDueDate(dto.dueDate());
        task.setAssignedUser(assignedUser);
        task.setProject(project);

        // Автоматичний перехід статусу
        task = checkAutoStatusTransition(task, dto);

        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTaskStatus(Long taskId, TaskStatus newStatus) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NoSuchElementException("Task not found with ID: " + taskId));

        // --- ЛОГІКА STATUS FLOW ---
        TaskStatus currentStatus = task.getStatus();

        boolean isValidTransition = switch (currentStatus) {
            case TODO -> newStatus == TaskStatus.IN_PROGRESS;
            case IN_PROGRESS -> newStatus == TaskStatus.IN_REVIEW || newStatus == TaskStatus.TODO;
            case IN_REVIEW -> newStatus == TaskStatus.DONE || newStatus == TaskStatus.IN_PROGRESS;
            case DONE -> false;
        };

        if (!isValidTransition) {
            throw new IllegalArgumentException(
                    String.format("Invalid status transition: %s -> %s", currentStatus, newStatus)
            );
        }

        task.setStatus(newStatus);
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new NoSuchElementException("Task not found with ID: " + id);
        }
        taskRepository.deleteById(id);
    }
}
