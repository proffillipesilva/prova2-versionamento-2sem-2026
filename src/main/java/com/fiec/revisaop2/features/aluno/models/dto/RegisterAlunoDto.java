package com.fiec.revisaop2.features.aluno.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterAlunoDto {
    private String email;
    private String password;
    private String name;
}
