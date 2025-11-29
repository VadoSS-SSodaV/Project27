package dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ProjectRequestDto(
        @NotBlank(message = "Project name is required")
        @Size(max = 255, message = "Project name cannot exceed 255 characters")
        String name,

        String description,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @FutureOrPresent(message = "End date cannot be in the past")
        LocalDate endDate
) {}