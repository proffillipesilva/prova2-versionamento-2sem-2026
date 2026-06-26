package com.fiec.revisaop2.features.aluno.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterAlunoDto {
    private String email;
    private String password;
    private String name;
    private String fcmToken;
}