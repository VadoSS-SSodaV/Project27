package repository;

import entity.Task;
import enums.TaskPriority;
import enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Метод для бізнес-правила: "Cannot delete project with active tasks"
    boolean existsByProjectIdAndStatusIsNot(Long projectId, TaskStatus status);

    @Query("""
        SELECT t FROM Task t 
        LEFT JOIN t.assignedUser u
        LEFT JOIN t.project p
        WHERE 
            (:userId IS NULL OR u.id = :userId) AND
            (:projectId IS NULL OR p.id = :projectId) AND
            (:status IS NULL OR t.status = :status) AND
            (:priority IS NULL OR t.priority = :priority)
        ORDER BY t.dueDate ASC
    """)
    List<Task> findTasksByFilters(
            @Param("userId") Long userId,
            @Param("projectId") Long projectId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority
    );
}