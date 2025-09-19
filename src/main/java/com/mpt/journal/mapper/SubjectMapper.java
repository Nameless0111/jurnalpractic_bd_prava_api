package com.mpt.journal.mapper;

import com.mpt.journal.dto.SubjectDto;
import com.mpt.journal.entity.jpa.SubjectJpa;
import org.springframework.stereotype.Component;

@Component
public class SubjectMapper {

    public SubjectDto toDto(SubjectJpa subject) {
        if (subject == null) {
            return null;
        }
        
        SubjectDto dto = new SubjectDto();
        dto.setId(subject.getId());
        dto.setName(subject.getName());
        dto.setDescription(subject.getDescription());
        
        return dto;
    }

    public SubjectJpa toEntity(SubjectDto dto) {
        if (dto == null) {
            return null;
        }
        
        SubjectJpa subject = new SubjectJpa();
        subject.setId(dto.getId());
        subject.setName(dto.getName());
        subject.setDescription(dto.getDescription());
        
        return subject;
    }
}
