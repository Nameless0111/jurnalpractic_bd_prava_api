package com.mpt.journal.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mpt.journal.dto.StudentDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Тесты для проверки API через MockMvc (аналог Postman)
 * Эти тесты можно использовать как примеры для тестирования в Postman
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
public class PostmanApiTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    public void testGetAllStudents() throws Exception {
        setup();
        
        // GET /api/students - получить всех студентов
        mockMvc.perform(get("/api/students")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testCreateStudent() throws Exception {
        setup();
        
        // POST /api/students - создать нового студента
        StudentDto student = new StudentDto();
        student.setName("Тест");
        student.setLastName("Тестов");
        student.setFirstName("Тестович");

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Тест"));
    }

    @Test
    public void testGetStudentById() throws Exception {
        setup();
        
        // GET /api/students/1 - получить студента по ID
        mockMvc.perform(get("/api/students/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void testUpdateStudent() throws Exception {
        setup();
        
        // PUT /api/students/1 - обновить студента
        StudentDto student = new StudentDto();
        student.setName("Обновленный");
        student.setLastName("Студент");
        student.setFirstName("Тестович");

        mockMvc.perform(put("/api/students/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Обновленный"));
    }

    @Test
    public void testDeleteStudent() throws Exception {
        setup();
        
        // DELETE /api/students/1 - удалить студента
        mockMvc.perform(delete("/api/students/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testSearchStudents() throws Exception {
        setup();
        
        // GET /api/students/search?name=Тест - поиск студентов по имени
        mockMvc.perform(get("/api/students/search")
                .param("name", "Тест")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }
}
