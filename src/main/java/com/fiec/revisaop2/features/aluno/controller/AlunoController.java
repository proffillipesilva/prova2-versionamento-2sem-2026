package com.fiec.revisaop2.features.aluno.controller;

import com.fiec.revisaop2.features.aluno.models.dto.LoginAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.RegisterAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.ResponseAlunoDto;
import com.fiec.revisaop2.features.aluno.services.AlunoService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/alunos")
@AllArgsConstructor
@CrossOrigin(origins = "*") // permite chamadas do front-end React
public class AlunoController {

    private AlunoService alunoService;

    @PostMapping("/register")
    ResponseEntity<Void> registraAluno(@RequestBody RegisterAlunoDto registerAlunoDto) {
        alunoService.registraAluno(registerAlunoDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    ResponseEntity<ResponseAlunoDto> logaAluno(@RequestBody LoginAlunoDto loginAlunoDto) {
        ResponseAlunoDto usuarioLogado = alunoService.loginAluno(loginAlunoDto);
        return ResponseEntity.ok().body(usuarioLogado);
    }

    // @RequestPart é necessário para receber MultipartFile corretamente
    @PutMapping(value = "/photo/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<Void> atualizaImagem(
            @RequestPart("file") MultipartFile multipartFile,
            @PathVariable("id") String userId) {
        alunoService.insereImagem(multipartFile, userId);
        return ResponseEntity.ok().build();
    }
}