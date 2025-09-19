package com.mpt.journal.controller.api;

import com.mpt.journal.dto.SubjectDto;
import com.mpt.journal.entity.jpa.SubjectJpa;
import com.mpt.journal.mapper.SubjectMapper;
import com.mpt.journal.service.jpa.SubjectJpaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subjects")
public class SubjectApiController {

    @Autowired
    private SubjectJpaService subjectService;
    
    @Autowired
    private SubjectMapper subjectMapper;

    // GET /api/subjects - получить все предметы
    @GetMapping
    public ResponseEntity<List<SubjectDto>> getAllSubjects() {
        List<SubjectJpa> subjects = subjectService.page(0, 1000).getContent();
        List<SubjectDto> subjectDtos = subjects.stream()
                .map(subjectMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(subjectDtos);
    }

    // GET /api/subjects/{id} - получить предмет по ID
    @GetMapping("/{id}")
    public ResponseEntity<SubjectDto> getSubjectById(@PathVariable Long id) {
        Optional<SubjectJpa> subject = subjectService.findById(id);
        return subject.map(subjectMapper::toDto)
                     .map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/subjects - создать новый предмет
    @PostMapping
    public ResponseEntity<SubjectDto> createSubject(@Valid @RequestBody SubjectDto subjectDto) {
        SubjectJpa subject = subjectMapper.toEntity(subjectDto);
        SubjectJpa createdSubject = subjectService.create(subject);
        SubjectDto createdDto = subjectMapper.toDto(createdSubject);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDto);
    }

    // PUT /api/subjects/{id} - обновить предмет
    @PutMapping("/{id}")
    public ResponseEntity<SubjectDto> updateSubject(@PathVariable Long id, @Valid @RequestBody SubjectDto subjectDto) {
        Optional<SubjectJpa> existingSubject = subjectService.findById(id);
        if (existingSubject.isPresent()) {
            SubjectJpa subject = subjectMapper.toEntity(subjectDto);
            subject.setId(id);
            SubjectJpa updatedSubject = subjectService.update(subject);
            SubjectDto updatedDto = subjectMapper.toDto(updatedSubject);
            return ResponseEntity.ok(updatedDto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /api/subjects/{id} - удалить предмет
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        Optional<SubjectJpa> subject = subjectService.findById(id);
        if (subject.isPresent()) {
            subjectService.physicalDelete(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/subjects/search?name={name} - поиск предметов по названию
    @GetMapping("/search")
    public ResponseEntity<List<SubjectDto>> searchSubjectsByName(@RequestParam String name) {
        List<SubjectJpa> subjects = subjectService.searchByName(name, 0, 1000).getContent();
        List<SubjectDto> subjectDtos = subjects.stream()
                .map(subjectMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(subjectDtos);
    }
}
