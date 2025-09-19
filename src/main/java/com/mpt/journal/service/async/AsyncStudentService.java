package com.mpt.journal.service.async;

import com.mpt.journal.dto.StudentDto;
import com.mpt.journal.entity.jpa.StudentJpa;
import com.mpt.journal.mapper.StudentMapper;
import com.mpt.journal.service.jpa.StudentJpaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class AsyncStudentService {

    @Autowired
    private StudentJpaService studentService;
    
    @Autowired
    private StudentMapper studentMapper;

    @Async
    public CompletableFuture<List<StudentDto>> getAllStudentsAsync() {
        try {
            // Имитация долгой операции
            Thread.sleep(1000);
            
            List<StudentJpa> students = studentService.page(0, 1000, "id", "asc").getContent();
            List<StudentDto> studentDtos = students.stream()
                    .map(studentMapper::toDto)
                    .collect(Collectors.toList());
            
            return CompletableFuture.completedFuture(studentDtos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        }
    }

    @Async
    public CompletableFuture<StudentDto> createStudentAsync(StudentDto studentDto) {
        try {
            // Имитация долгой операции
            Thread.sleep(500);
            
            StudentJpa student = studentMapper.toEntity(studentDto);
            StudentJpa createdStudent = studentService.create(student);
            StudentDto createdDto = studentMapper.toDto(createdStudent);
            
            return CompletableFuture.completedFuture(createdDto);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        }
    }

    @Async
    public CompletableFuture<List<StudentDto>> searchStudentsAsync(String searchTerm) {
        try {
            // Имитация долгой операции поиска
            Thread.sleep(800);
            
            List<StudentJpa> students = studentService.searchByName(searchTerm, 0, 1000).getContent();
            List<StudentDto> studentDtos = students.stream()
                    .map(studentMapper::toDto)
                    .collect(Collectors.toList());
            
            return CompletableFuture.completedFuture(studentDtos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        }
    }
}
