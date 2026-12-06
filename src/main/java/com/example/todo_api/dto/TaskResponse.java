package com.example.todo_api.dto;

import com.example.todo_api.entity.Priority;
import com.example.todo_api.entity.Task;
import com.example.todo_api.entity.User;

import java.time.LocalDateTime;

public record TaskResponse(Long id,
                           String title,
                           String description,
                           Priority priority,
                           boolean completed,
                           Long authorId,
                           String authorName,
                           LocalDateTime createdAt,
                           LocalDateTime updatedAt) {

    public static TaskResponse from(Task task) {
        User author = task.getCreatedBy();

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.isCompleted(),
                author != null ? author.getId() : null,
                author != null ? author.getFirstName() + " " + author.getLastName() : null,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
