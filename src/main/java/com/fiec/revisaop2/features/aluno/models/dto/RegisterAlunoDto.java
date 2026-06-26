package com.fiec.revisaop2.features.aluno.models.dto;

import com.fiec.revisaop2.features.aluno.models.entities.Aluno;
import lombok.Data;

@Data
public class RegisterAlunoDto {
    private String email;
    private String password;
    private String name;

    public Aluno toEntity() {
        return Aluno.builder()
                .email(this.email)
                .password(this.password)
                .name(this.name)
                .build();
    }
}