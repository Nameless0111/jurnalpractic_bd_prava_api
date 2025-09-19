package com.mpt.journal.controller.api;

import com.mpt.journal.dto.GradeDto;
import com.mpt.journal.entity.jpa.GradeJpa;
import com.mpt.journal.mapper.GradeMapper;
import com.mpt.journal.service.jpa.GradeJpaService;
import com.mpt.journal.service.jpa.StudentJpaService;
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
@RequestMapping("/api/grades")
public class GradeApiController {

    @Autowired
    private GradeJpaService gradeService;
    
    @Autowired
    private StudentJpaService studentService;
    
    @Autowired
    private SubjectJpaService subjectService;
    
    @Autowired
    private GradeMapper gradeMapper;

    // GET /api/grades - получить все оценки
    @GetMapping
    public ResponseEntity<List<GradeDto>> getAllGrades() {
        List<GradeJpa> grades = gradeService.page(0, 1000).getContent();
        List<GradeDto> gradeDtos = grades.stream()
                .map(gradeMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(gradeDtos);
    }

    // GET /api/grades/{id} - получить оценку по ID
    @GetMapping("/{id}")
    public ResponseEntity<GradeDto> getGradeById(@PathVariable Long id) {
        Optional<GradeJpa> grade = gradeService.findById(id);
        return grade.map(gradeMapper::toDto)
                   .map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/grades - создать новую оценку
    @PostMapping
    public ResponseEntity<GradeDto> createGrade(@Valid @RequestBody GradeDto gradeDto) {
        GradeJpa grade = gradeMapper.toEntity(gradeDto);
        
        // Установка студента и предмета
        studentService.findById(gradeDto.getStudentId()).ifPresent(grade::setStudent);
        subjectService.findById(gradeDto.getSubjectId()).ifPresent(grade::setSubject);
        
        GradeJpa createdGrade = gradeService.create(grade);
        GradeDto createdDto = gradeMapper.toDto(createdGrade);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDto);
    }

    // PUT /api/grades/{id} - обновить оценку
    @PutMapping("/{id}")
    public ResponseEntity<GradeDto> updateGrade(@PathVariable Long id, @Valid @RequestBody GradeDto gradeDto) {
        Optional<GradeJpa> existingGrade = gradeService.findById(id);
        if (existingGrade.isPresent()) {
            GradeJpa grade = gradeMapper.toEntity(gradeDto);
            grade.setId(id);
            
            // Установка студента и предмета
            studentService.findById(gradeDto.getStudentId()).ifPresent(grade::setStudent);
            subjectService.findById(gradeDto.getSubjectId()).ifPresent(grade::setSubject);
            
            GradeJpa updatedGrade = gradeService.update(grade);
            GradeDto updatedDto = gradeMapper.toDto(updatedGrade);
            return ResponseEntity.ok(updatedDto);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /api/grades/{id} - удалить оценку
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrade(@PathVariable Long id) {
        Optional<GradeJpa> grade = gradeService.findById(id);
        if (grade.isPresent()) {
            gradeService.physicalDelete(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/grades/student/{studentId} - получить оценки студента
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<GradeDto>> getGradesByStudent(@PathVariable Long studentId) {
        List<GradeJpa> grades = gradeService.page(0, 1000).getContent();
        List<GradeDto> gradeDtos = grades.stream()
                .filter(grade -> grade.getStudent() != null && grade.getStudent().getId().equals(studentId))
                .map(gradeMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(gradeDtos);
    }

    // GET /api/grades/subject/{subjectId} - получить оценки по предмету
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<List<GradeDto>> getGradesBySubject(@PathVariable Long subjectId) {
        List<GradeJpa> grades = gradeService.page(0, 1000).getContent();
        List<GradeDto> gradeDtos = grades.stream()
                .filter(grade -> grade.getSubject() != null && grade.getSubject().getId().equals(subjectId))
                .map(gradeMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(gradeDtos);
    }
}
