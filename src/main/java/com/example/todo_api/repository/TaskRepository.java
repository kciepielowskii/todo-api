package com.example.todo_api.repository;

import com.example.todo_api.dto.TaskResponse;
import com.example.todo_api.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
