package com.mpt.journal.controller.api;

import com.mpt.journal.dto.StudentDto;
import com.mpt.journal.entity.jpa.StudentJpa;
import com.mpt.journal.mapper.StudentMapper;
import com.mpt.journal.service.jpa.StudentJpaService;
import com.mpt.journal.service.jpa.GroupJpaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "API для управления студентами")
public class StudentApiController {

    @Autowired
    private StudentJpaService studentService;
    
    @Autowired
    private GroupJpaService groupService;
    
    @Autowired
    private StudentMapper studentMapper;

    @Operation(summary = "Получить всех студентов", description = "Возвращает список всех студентов в системе")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список студентов успешно получен"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    @GetMapping
    public ResponseEntity<List<StudentDto>> getAllStudents() {
        List<StudentJpa> students = studentService.page(0, 1000, "id", "asc").getContent();
        List<StudentDto> studentDtos = students.stream()
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(studentDtos);
    }

    @Operation(summary = "Получить студента по ID", description = "Возвращает информацию о студенте по его идентификатору")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Студент найден"),
            @ApiResponse(responseCode = "404", description = "Студент не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getStudentById(
            @Parameter(description = "ID студента") @PathVariable Long id) {
        Optional<StudentJpa> student = studentService.findById(id);
        return student.map(studentMapper::toDto)
                     .map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Создать нового студента", description = "Создает нового студента в системе")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Студент успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных")
    })
    @PostMapping
    public ResponseEntity<StudentDto> createStudent(@Valid @RequestBody StudentDto studentDto) {
        StudentJpa student = studentMapper.toEntity(studentDto);
        
        // Установка группы если указана
        if (studentDto.getGroupId() != null) {
            groupService.findById(studentDto.getGroupId()).ifPresent(student::setGroup);
        }
        
        StudentJpa createdStudent = studentService.create(student);
        StudentDto createdDto = studentMapper.toDto(createdStudent);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDto);
    }

    // PUT /api/students/{id} - обновить студента
    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentDto studentDto) {
        Optional<StudentJpa> existingStudent = studentService.findById(id);
        if (existingStudent.isPresent()) {
            StudentJpa student = studentMapper.toEntity(studentDto);
            student.setId(id);
            
            // Установка группы если указана
            if (studentDto.getGroupId() != null) {
                groupService.findById(studentDto.getGroupId()).ifPresent(student::setGroup);
            } else {
                student.setGroup(null);
            }
            
            StudentJpa updatedStudent = studentService.update(student);
            StudentDto updatedDto = studentMapper.toDto(updatedStudent);
            return ResponseEntity.ok(updatedDto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /api/students/{id} - удалить студента
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        Optional<StudentJpa> student = studentService.findById(id);
        if (student.isPresent()) {
            studentService.physicalDelete(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/students/search?name={name} - поиск студентов по имени
    @GetMapping("/search")
    public ResponseEntity<List<StudentDto>> searchStudentsByName(@RequestParam String name) {
        List<StudentJpa> students = studentService.searchByName(name, 0, 1000).getContent();
        List<StudentDto> studentDtos = students.stream()
                .map(studentMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(studentDtos);
    }
}
