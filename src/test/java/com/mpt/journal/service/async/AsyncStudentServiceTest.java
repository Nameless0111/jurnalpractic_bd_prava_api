package com.mpt.journal.service.async;

import com.mpt.journal.dto.StudentDto;
import com.mpt.journal.entity.jpa.StudentJpa;
import com.mpt.journal.mapper.StudentMapper;
import com.mpt.journal.service.jpa.StudentJpaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class AsyncStudentServiceTest {

    @Autowired
    private AsyncStudentService asyncStudentService;

    @MockBean
    private StudentJpaService studentService;

    @MockBean
    private StudentMapper studentMapper;

    @Test
    public void testGetAllStudentsAsync() throws Exception {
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
                .thenReturn(new PageImpl<>(Arrays.asList(student1, student2)));
        when(studentMapper.toDto(student1)).thenReturn(dto1);
        when(studentMapper.toDto(student2)).thenReturn(dto2);

        // Выполнение
        CompletableFuture<List<StudentDto>> future = asyncStudentService.getAllStudentsAsync();
        List<StudentDto> result = future.get();

        // Проверка
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Иван", result.get(0).getName());
        assertEquals("Петр", result.get(1).getName());
    }

    @Test
    public void testCreateStudentAsync() throws Exception {
        // Подготовка данных
        StudentDto inputDto = new StudentDto(null, "Тест", "Тестов", "Тестович", null, null);
        StudentJpa createdStudent = new StudentJpa();
        createdStudent.setId(1L);
        createdStudent.setName("Тест");
        createdStudent.setLastName("Тестов");
        createdStudent.setFirstName("Тестович");
        StudentDto outputDto = new StudentDto(1L, "Тест", "Тестов", "Тестович", null, null);

        when(studentMapper.toEntity(inputDto)).thenReturn(createdStudent);
        when(studentService.create(createdStudent)).thenReturn(createdStudent);
        when(studentMapper.toDto(createdStudent)).thenReturn(outputDto);

        // Выполнение
        CompletableFuture<StudentDto> future = asyncStudentService.createStudentAsync(inputDto);
        StudentDto result = future.get();

        // Проверка
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Тест", result.getName());
    }

    @Test
    public void testSearchStudentsAsync() throws Exception {
        // Подготовка данных
        StudentJpa student = new StudentJpa();
        student.setId(1L);
        student.setName("Тест");
        student.setLastName("Тестов");
        student.setFirstName("Тестович");

        StudentDto dto = new StudentDto(1L, "Тест", "Тестов", "Тестович", null, null);

        when(studentService.searchByName("Тест", 0, 1000))
                .thenReturn(new PageImpl<>(Arrays.asList(student)));
        when(studentMapper.toDto(student)).thenReturn(dto);

        // Выполнение
        CompletableFuture<List<StudentDto>> future = asyncStudentService.searchStudentsAsync("Тест");
        List<StudentDto> result = future.get();

        // Проверка
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Тест", result.get(0).getName());
    }
}
