package com.fiec.revisaop2.features.aluno.models.dto;

import com.fiec.revisaop2.features.aluno.models.entities.Aluno;
import lombok.Data;

import java.util.UUID;

@Data
public class ResponseAlunoDto {
    private Integer id;
    private String email;
    private String name;
    private String fcmToken;
    private String imageUrl;

    public static ResponseAlunoDto fromEntity(Aluno aluno) {
        ResponseAlunoDto dto = new ResponseAlunoDto();
        dto.setId(aluno.getId());
        dto.setEmail(aluno.getEmail());
        dto.setName(aluno.getName());
        dto.setFcmToken(aluno.getFcmToken());
        dto.setImageUrl(aluno.getImageUrl());
        return dto;
    }
}