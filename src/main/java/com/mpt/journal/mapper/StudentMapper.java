package com.mpt.journal.mapper;

import com.mpt.journal.dto.StudentDto;
import com.mpt.journal.entity.jpa.StudentJpa;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentDto toDto(StudentJpa student) {
        if (student == null) {
            return null;
        }
        
        StudentDto dto = new StudentDto();
        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setLastName(student.getLastName());
        dto.setFirstName(student.getFirstName());
        
        if (student.getGroup() != null) {
            dto.setGroupId(student.getGroup().getId());
            dto.setGroupName(student.getGroup().getName());
        }
        
        return dto;
    }

    public StudentJpa toEntity(StudentDto dto) {
        if (dto == null) {
            return null;
        }
        
        StudentJpa student = new StudentJpa();
        student.setId(dto.getId());
        student.setName(dto.getName());
        student.setLastName(dto.getLastName());
        student.setFirstName(dto.getFirstName());
        
        // Группа будет установлена отдельно через сервис
        return student;
    }
}
