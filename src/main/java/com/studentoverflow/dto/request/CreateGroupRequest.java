package com.studentoverflow.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Dati inviati per creare un nuovo gruppo di studio
@Getter @Setter
public class CreateGroupRequest {

    @NotBlank(message = "Il nome del gruppo è obbligatorio")
    @Size(max = 100)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotBlank(message = "La materia è obbligatoria")
    @Size(max = 100)
    private String subject;

    // 0 = nessun limite di membri
    @Min(value = 0, message = "Il limite membri deve essere >= 0")
    private int maxMembers = 0;

    // true = visibile nella lista pubblica
    private boolean isPublic = true;
}
