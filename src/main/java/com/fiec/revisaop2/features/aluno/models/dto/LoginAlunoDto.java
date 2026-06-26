package com.fiec.revisaop2.features.aluno.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginAlunoDto {
    private String email;
    private String password;
}