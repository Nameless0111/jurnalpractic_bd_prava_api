package com.mpt.journal.mapper;

import com.mpt.journal.dto.GradeDto;
import com.mpt.journal.entity.jpa.GradeJpa;
import org.springframework.stereotype.Component;

@Component
public class GradeMapper {

    public GradeDto toDto(GradeJpa grade) {
        if (grade == null) {
            return null;
        }
        
        GradeDto dto = new GradeDto();
        dto.setId(grade.getId());
        dto.setGrade(grade.getGrade());
        dto.setGradeDate(grade.getGradeDate());
        
        if (grade.getStudent() != null) {
            dto.setStudentId(grade.getStudent().getId());
            dto.setStudentName(grade.getStudent().getName() + " " + grade.getStudent().getLastName());
        }
        
        if (grade.getSubject() != null) {
            dto.setSubjectId(grade.getSubject().getId());
            dto.setSubjectName(grade.getSubject().getName());
        }
        
        return dto;
    }

    public GradeJpa toEntity(GradeDto dto) {
        if (dto == null) {
            return null;
        }
        
        GradeJpa grade = new GradeJpa();
        grade.setId(dto.getId());
        grade.setGrade(dto.getGrade());
        grade.setGradeDate(dto.getGradeDate());
        
        // Студент и предмет будут установлены отдельно через сервис
        return grade;
    }
}
