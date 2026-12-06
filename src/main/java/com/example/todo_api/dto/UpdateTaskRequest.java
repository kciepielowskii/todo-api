package com.example.todo_api.dto;

import com.example.todo_api.entity.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTaskRequest(@NotBlank(message = "Tytuł jest wymagany.")
                                @Size(max = 100, message = "Tytuł może mieć maksymalnie 100 znaków.")
                                String title,
                                @Size(max = 1000, message = "Opis może mieć maksymalnie 1000 znaków.")
                                String description,
                                @NotNull(message = "Proszę zaznaczyć priorytet.")
                                Priority priority,
                                @NotNull(message = "Proszę określić, czy zadanie jest ukończone.")
                                Boolean completed) {}
