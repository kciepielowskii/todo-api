package com.example.todo_api;

import com.example.todo_api.entity.Priority;
import com.example.todo_api.entity.Task;
import com.example.todo_api.entity.User;
import com.example.todo_api.repository.TaskRepository;
import com.example.todo_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User author;

    @BeforeEach
    void setUp() {
        // Kolejność ma znaczenie: tasks ma klucz obcy do users
        taskRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setFirstName("Jan");
        user.setLastName("Nowak");
        user.setEmail("jan@example.com");
        author = userRepository.save(user);
    }

    @Test
    void createTask_whenRequestIsValid_savesTaskInDatabase() throws Exception {
        // given
        String body = """
                {"title": "Zrobić zakupy", "description": "Biedronka", "priority": "HIGH", "createdById": %d}
                """.formatted(author.getId());

        // when & then (odpowiedź HTTP)
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Zrobić zakupy"))
                .andExpect(jsonPath("$.authorId").value(author.getId()))
                .andExpect(jsonPath("$.authorName").value("Jan Nowak"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        // then (stan bazy)
        List<Task> tasks = taskRepository.findAll();
        assertThat(tasks).hasSize(1);
        Task saved = tasks.getFirst();
        assertThat(saved.getTitle()).isEqualTo("Zrobić zakupy");
        assertThat(saved.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(saved.getCreatedBy().getId()).isEqualTo(author.getId());
    }

    @Test
    void createTask_whenAuthorNotFound_returns404AndSavesNothing() throws Exception {
        // given
        Long nonExistentId = author.getId() + 1000;
        String body = """
                {"title": "Zrobić zakupy", "description": "Biedronka", "priority": "HIGH", "createdById": %d}
                """.formatted(nonExistentId);

        // when & then
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Nie znaleziono użytkownika o id: " + nonExistentId));

        // then (stan bazy)
        assertThat(taskRepository.count()).isZero();
    }

    private Task saveTask(String title, Priority priority) {
        Task task = new Task();
        task.setTitle(title);
        task.setPriority(priority);
        task.setCreatedBy(author);
        return taskRepository.save(task);
    }
}
