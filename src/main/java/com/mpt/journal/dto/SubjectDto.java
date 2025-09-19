package com.mpt.journal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SubjectDto {
    
    private Long id;
    
    @NotBlank(message = "Название предмета не может быть пустым")
    @Size(min = 2, max = 150, message = "Название предмета должно содержать от 2 до 150 символов")
    private String name;
    
    @Size(max = 255, message = "Описание не может превышать 255 символов")
    private String description;

    // Конструкторы
    public SubjectDto() {}

    public SubjectDto(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
