package com.studentoverflow.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Dati modificabili di un gruppo; tutti i campi sono opzionali
@Getter @Setter
public class UpdateGroupRequest {

    @Size(max = 100)
    private String name;

    @Size(max = 2000)
    private String description;

    @Size(max = 100)
    private String subject;

    @Min(0)
    private Integer maxMembers;

    private Boolean isPublic;
}
