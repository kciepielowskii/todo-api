package com.example.todo_api.controller;

import com.example.todo_api.exception.ResourceNotFoundException;
import com.example.todo_api.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void createTask_whenBodyIsEmpty_returns400WithFieldErrors() throws Exception {
        // when & then
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Błąd walidacji danych."))
                .andExpect(jsonPath("$.errors.title").value("Tytuł jest wymagany."))
                .andExpect(jsonPath("$.errors.priority").value("Proszę zaznaczyć priorytet."))
                .andExpect(jsonPath("$.errors.createdById").value("Autor zadania jest wymagany."));

        verifyNoInteractions(taskService);
    }

    @Test
    void getTaskById_whenTaskNotFound_returns404() throws Exception {
        // given
        when(taskService.getTaskById(999L))
                .thenThrow(new ResourceNotFoundException("Nie znaleziono zadania o id: 999"));

        // when & then
        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Nie znaleziono zadania o id: 999"));
    }

    @Test
    void createTask_whenContentTypeIsNotJson_returns415() throws Exception {
        // when & then
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("abc"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.message").value("Nieobsługiwany format danych. Wyślij dane jako JSON."));

        verifyNoInteractions(taskService);
    }

    @Test
    void updateTask_whenMethodIsPatch_returns405WithAllowHeader() throws Exception {
        // when & then
        mockMvc.perform(patch("/api/tasks/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", containsString("PUT")))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Ta metoda HTTP nie jest obsługiwana dla tego adresu."));

        verifyNoInteractions(taskService);
    }

    @Test
    void createTask_whenDataIntegrityViolated_returns409WithoutSqlDetails() throws Exception {
        // given
        when(taskService.createTask(any()))
                .thenThrow(new DataIntegrityViolationException("duplicate key value violates unique constraint"));

        String body = """
            {"title": "Zakupy", "priority": "LOW", "createdById": 1}
            """;

        // when & then
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Operacja narusza spójność danych."))
                .andExpect(jsonPath("$.message").value(not(containsString("constraint"))));
    }
}
