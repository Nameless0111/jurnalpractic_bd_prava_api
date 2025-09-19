package com.mpt.journal.controller.api;

import com.mpt.journal.dto.StudentDto;
import com.mpt.journal.service.async.AsyncStudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/async/students")
@Tag(name = "Async Students", description = "Асинхронный API для управления студентами")
public class AsyncStudentApiController {

    @Autowired
    private AsyncStudentService asyncStudentService;

    @Operation(summary = "Получить всех студентов (асинхронно)", 
               description = "Возвращает список всех студентов в системе асинхронно")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список студентов успешно получен"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    @GetMapping
    public CompletableFuture<ResponseEntity<List<StudentDto>>> getAllStudentsAsync() {
        return asyncStudentService.getAllStudentsAsync()
                .thenApply(ResponseEntity::ok)
                .exceptionally(throwable -> ResponseEntity.internalServerError().build());
    }

    @Operation(summary = "Создать нового студента (асинхронно)", 
               description = "Создает нового студента в системе асинхронно")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Студент успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных")
    })
    @PostMapping
    public CompletableFuture<ResponseEntity<StudentDto>> createStudentAsync(@Valid @RequestBody StudentDto studentDto) {
        return asyncStudentService.createStudentAsync(studentDto)
                .thenApply(student -> ResponseEntity.status(201).body(student))
                .exceptionally(throwable -> ResponseEntity.badRequest().build());
    }

    @Operation(summary = "Поиск студентов (асинхронно)", 
               description = "Выполняет поиск студентов по имени асинхронно")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Поиск выполнен успешно"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    @GetMapping("/search")
    public CompletableFuture<ResponseEntity<List<StudentDto>>> searchStudentsAsync(@RequestParam String name) {
        return asyncStudentService.searchStudentsAsync(name)
                .thenApply(ResponseEntity::ok)
                .exceptionally(throwable -> ResponseEntity.internalServerError().build());
    }
}
