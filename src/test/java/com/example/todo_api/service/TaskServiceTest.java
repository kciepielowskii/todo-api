package com.example.todo_api.service;

import com.example.todo_api.dto.CreateTaskRequest;
import com.example.todo_api.dto.TaskResponse;
import com.example.todo_api.dto.UpdateTaskRequest;
import com.example.todo_api.entity.Priority;
import com.example.todo_api.entity.Task;
import com.example.todo_api.entity.User;
import com.example.todo_api.repository.TaskRepository;
import com.example.todo_api.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void getTaskById_whenTaskExists_returnsTask() {
        // given
        Task task = buildTask(50L, "Zrobić zakupy", Priority.LOW);
        when(taskRepository.findById(50L)).thenReturn(Optional.of(task));

        // when
        TaskResponse result = taskService.getTaskById(50L);

        // then
        assertThat(result.id()).isEqualTo(50L);
        assertThat(result.title()).isEqualTo("Zrobić zakupy");
        assertThat(result.priority()).isEqualTo(Priority.LOW);
    }

    @Test
    void getTaskById_whenTaskNotFound_throwsException() {
        // given
        Long nonExistentId = 999L;
        when(taskRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException e = assertThrows(EntityNotFoundException.class,
                () -> taskService.getTaskById(nonExistentId));
        assertThat(e.getMessage()).isEqualTo("Nie znaleziono zadania o id: 999");
    }

    @Test
    void deleteTaskById_whenTaskExists_deletesTask() {
        // given
        Task task = buildTask(50L, "Zrobić zakupy", Priority.LOW);
        when(taskRepository.findById(50L)).thenReturn(Optional.of(task));

        // when
        taskService.deleteTaskById(50L);

        // then
        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTaskById_whenTaskNotFound_throwsException() {
        // given
        Long nonExistentId = 999L;
        when(taskRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // when & then
        EntityNotFoundException e = assertThrows(EntityNotFoundException.class,
                () -> taskService.deleteTaskById(nonExistentId));
        assertThat(e.getMessage()).isEqualTo("Nie znaleziono zadania o id: 999");
        verify(taskRepository, never()).delete(any());
    }

    @Test
    void getAllTasks_whenTasksExist_returnsAllTasks() {
        // given
        Task task = buildTask(50L, "Zrobić zakupy", Priority.LOW);
        Task task1 = buildTask(60L, "Umyć naczynia", Priority.MEDIUM);
        Task task2 = buildTask(70L, "Zadzwonić do szefa", Priority.HIGH);
        List<Task> tasks = List.of(task, task1, task2);
        when(taskRepository.findAll()).thenReturn(tasks);

        // when
        List<TaskResponse> result = taskService.getAllTasks();

        // then
        assertThat(result).hasSize(3);
        assertThat(result).extracting(TaskResponse::id).containsExactly(50L, 60L, 70L);
    }

    @Test
    void getAllTasks_whenNoTasks_returnsEmptyList() {
        // given
        when(taskRepository.findAll()).thenReturn(List.of());

        // when
        List<TaskResponse> result = taskService.getAllTasks();

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void createTask_whenUserExists_createsTask() {
        // given
        User user = buildUser(100L, "Jan", "Nowak");
        when(userRepository.findById(100L)).thenReturn(Optional.of(user));
        CreateTaskRequest createTaskRequest = new CreateTaskRequest(
                "Zrobić zakupy",
                "Biedronka",
                Priority.LOW,
                100L);
        when(taskRepository.save(any(Task.class))).thenAnswer(
                invocation -> invocation.getArgument(0));

        // when
        TaskResponse result = taskService.createTask(createTaskRequest);

        // then
        assertThat(result.title()).isEqualTo("Zrobić zakupy");
        assertThat(result.description()).isEqualTo("Biedronka");
        assertThat(result.priority()).isEqualTo(Priority.LOW);
        assertThat(result.authorId()).isEqualTo(100L);
        assertThat(result.authorName()).isEqualTo("Jan Nowak");
        assertThat(result.completed()).isFalse();
    }

    @Test
    void createTask_whenUserNotFound_throwsException() {
        // given
        Long nonExistentId = 999L;
        when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());
        CreateTaskRequest createTaskRequest = new CreateTaskRequest(
                "Zrobić zakupy",
                "Biedronka",
                Priority.LOW,
                nonExistentId);

        // when & then
        EntityNotFoundException e = assertThrows(EntityNotFoundException.class,
                () -> taskService.createTask(createTaskRequest));
        assertThat(e.getMessage()).isEqualTo("Nie znaleziono użytkownika o id: 999");
        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateTask_whenTaskExists_updatesTask() {
        // given
        Task task = buildTask(50L, "Zrobić zakupy", Priority.LOW);
        when(taskRepository.findById(50L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(
                invocation -> invocation.getArgument(0));
        UpdateTaskRequest updateTaskRequest = new UpdateTaskRequest(
                "Zrobić zakupy dzisiaj",
                "Biedronka",
                Priority.HIGH,
                true);

        // when
        TaskResponse result = taskService.updateTask(50L, updateTaskRequest);

        // then
        assertThat(result.title()).isEqualTo("Zrobić zakupy dzisiaj");
        assertThat(result.description()).isEqualTo("Biedronka");
        assertThat(result.priority()).isEqualTo(Priority.HIGH);
        assertThat(result.id()).isEqualTo(50L);
        assertThat(result.completed()).isTrue();
    }

    @Test
    void updateTask_whenTaskNotFound_throwsException() {
        // given
        Long nonExistentId = 999L;
        when(taskRepository.findById(nonExistentId)).thenReturn(Optional.empty());
        UpdateTaskRequest updateTaskRequest = new UpdateTaskRequest(
                "Zrobić zakupy dzisiaj",
                "Biedronka",
                Priority.HIGH,
                true);

        // when & then
        EntityNotFoundException e = assertThrows(EntityNotFoundException.class,
                () -> taskService.updateTask(nonExistentId, updateTaskRequest));
        assertThat(e.getMessage()).isEqualTo("Nie znaleziono zadania o id: 999");
        verify(taskRepository, never()).save(any());
    }

    private Task buildTask(Long id, String title, Priority priority) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setPriority(priority);
        return task;
    }

    private User buildUser(Long id, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }
}
