package com.mpt.journal.controller.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mpt.journal.dto.StudentDto;
import com.mpt.journal.entity.jpa.StudentJpa;
import com.mpt.journal.mapper.StudentMapper;
import com.mpt.journal.service.jpa.StudentJpaService;
import com.mpt.journal.service.jpa.GroupJpaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentApiController.class)
public class StudentApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentJpaService studentService;

    @MockBean
    private GroupJpaService groupService;

    @MockBean
    private StudentMapper studentMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testGetAllStudents() throws Exception {
        // Подготовка данных
        StudentJpa student1 = new StudentJpa();
        student1.setId(1L);
        student1.setName("Иван");
        student1.setLastName("Иванов");
        student1.setFirstName("Иванович");

        StudentJpa student2 = new StudentJpa();
        student2.setId(2L);
        student2.setName("Петр");
        student2.setLastName("Петров");
        student2.setFirstName("Петрович");

        StudentDto dto1 = new StudentDto(1L, "Иван", "Иванов", "Иванович", null, null);
        StudentDto dto2 = new StudentDto(2L, "Петр", "Петров", "Петрович", null, null);

        when(studentService.page(0, 1000, "id", "asc"))
                .thenReturn(org.springframework.data.domain.PageImpl.of(Arrays.asList(student1, student2)));
        when(studentMapper.toDto(student1)).thenReturn(dto1);
        when(studentMapper.toDto(student2)).thenReturn(dto2);

        // Выполнение и проверка
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Иван"))
                .andExpect(jsonPath("$[1].name").value("Петр"));
    }

    @Test
    public void testGetStudentById() throws Exception {
        // Подготовка данных
        StudentJpa student = new StudentJpa();
        student.setId(1L);
        student.setName("Иван");
        student.setLastName("Иванов");
        student.setFirstName("Иванович");

        StudentDto dto = new StudentDto(1L, "Иван", "Иванов", "Иванович", null, null);

        when(studentService.findById(1L)).thenReturn(Optional.of(student));
        when(studentMapper.toDto(student)).thenReturn(dto);

        // Выполнение и проверка
        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.lastName").value("Иванов"));
    }

    @Test
    public void testGetStudentByIdNotFound() throws Exception {
        when(studentService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/students/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreateStudent() throws Exception {
        // Подготовка данных
        StudentDto inputDto = new StudentDto(null, "Иван", "Иванов", "Иванович", null, null);
        StudentJpa createdStudent = new StudentJpa();
        createdStudent.setId(1L);
        createdStudent.setName("Иван");
        createdStudent.setLastName("Иванов");
        createdStudent.setFirstName("Иванович");
        StudentDto outputDto = new StudentDto(1L, "Иван", "Иванов", "Иванович", null, null);

        when(studentMapper.toEntity(inputDto)).thenReturn(createdStudent);
        when(studentService.create(createdStudent)).thenReturn(createdStudent);
        when(studentMapper.toDto(createdStudent)).thenReturn(outputDto);

        // Выполнение и проверка
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputDto)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"));
    }

    @Test
    public void testDeleteStudent() throws Exception {
        StudentJpa student = new StudentJpa();
        student.setId(1L);
        when(studentService.findById(1L)).thenReturn(Optional.of(student));

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteStudentNotFound() throws Exception {
        when(studentService.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/students/999"))
                .andExpect(status().isNotFound());
    }
}
