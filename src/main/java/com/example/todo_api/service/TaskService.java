package com.example.todo_api.service;

import com.example.todo_api.dto.CreateTaskRequest;
import com.example.todo_api.dto.TaskResponse;
import com.example.todo_api.dto.UpdateTaskRequest;
import com.example.todo_api.entity.Task;
import com.example.todo_api.entity.User;
import com.example.todo_api.repository.TaskRepository;
import com.example.todo_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll().stream()
                .map(TaskResponse::from)
                .toList();
    }

    public TaskResponse getTaskById(Long id) {
        Task task = findTaskOrThrow(id);
        return TaskResponse.from(task);
    }

    public void deleteTaskById(Long id) {
        Task task = findTaskOrThrow(id);
        taskRepository.delete(task);
    }

    public TaskResponse createTask(CreateTaskRequest createTaskRequest) {
        User user = userRepository.findById(createTaskRequest.createdById())
                .orElseThrow(() -> new EntityNotFoundException("Nie znaleziono użytkownika o id: " + createTaskRequest.createdById()));
        Task task = new Task();
        task.setTitle(createTaskRequest.title());
        task.setDescription(createTaskRequest.description());
        task.setPriority(createTaskRequest.priority());
        task.setCreatedBy(user);
        Task saved = taskRepository.save(task);
        return TaskResponse.from(saved);
    }

    public TaskResponse updateTask(Long id, UpdateTaskRequest updateTaskRequest) {
        Task task = findTaskOrThrow(id);
        task.setTitle(updateTaskRequest.title());
        task.setDescription(updateTaskRequest.description());
        task.setPriority(updateTaskRequest.priority());
        task.setCompleted(updateTaskRequest.completed());
        Task saved = taskRepository.save(task);
        return TaskResponse.from(saved);
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Nie znaleziono zadania o id: " + id));
    }
}
