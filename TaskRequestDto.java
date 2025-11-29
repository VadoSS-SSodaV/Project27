package dto;

import jakarta.validation.constraints.*;
import enums.TaskPriority;
import java.time.LocalDate;

public record TaskRequestDto(
        @NotBlank(message = "Title cannot be empty")
        @Size(max = 255, message = "Title must be less than 255 characters")
        String title,

        String description,

        @NotNull(message = "Priority is required")
        TaskPriority priority,

        @FutureOrPresent(message = "DueDate cannot be in the past")
        @NotNull(message = "DueDate is required")
        LocalDate dueDate,

        @NotNull(message = "User ID is required for assignment")
        Long assignedUserId,

        @NotNull(message = "Project ID is required")
        Long projectId
) {}
