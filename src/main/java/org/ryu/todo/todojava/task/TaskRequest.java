package org.ryu.todo.todojava.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;

public record TaskRequest (
        @NotBlank @Size(max = 255) String title,
        @Size(max = 5000) String description,
        TaskStatus status,
        LocalDate dueDate) {
}
