package com.fiec.revisaop2.features.aluno.services.impl;

import com.fiec.revisaop2.features.aluno.models.dto.LoginAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.RegisterAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.ResponseAlunoDto;
import com.fiec.revisaop2.features.aluno.models.entities.Aluno;
import com.fiec.revisaop2.features.aluno.repositories.AlunoRepository;
import com.fiec.revisaop2.features.aluno.services.AlunoService;
import com.fiec.revisaop2.features.eventos.KafkaProducer;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.UUID;

@Service
@AllArgsConstructor
public class AlunoServiceImpl implements AlunoService {

    // Repositório para persistir e buscar alunos no banco
    private final AlunoRepository alunoRepository;

    // Producer Kafka para enviar evento após upload da imagem
    private final KafkaProducer kafkaProducer;

    @Override
    public void registraAluno(RegisterAlunoDto registerAlunoDto) {
        // Cria e salva o aluno no banco de dados
        Aluno aluno = Aluno.builder()
                .email(registerAlunoDto.getEmail())
                .password(registerAlunoDto.getPassword())
                .name(registerAlunoDto.getName())
                .fcmToken(registerAlunoDto.getFcmToken())
                .build();

        alunoRepository.save(aluno);
    }

    @Override
    public ResponseAlunoDto loginAluno(LoginAlunoDto loginAlunoDto) {
        // Busca o aluno pelo email e password
        Aluno aluno = alunoRepository
                .findByEmailAndPassword(loginAlunoDto.getEmail(), loginAlunoDto.getPassword())
                .orElseThrow(() -> new RuntimeException("Email ou senha inválidos"));

        // Mapeia para o DTO de resposta
        ResponseAlunoDto response = new ResponseAlunoDto();
        response.setEmail(aluno.getEmail());
        response.setName(aluno.getName());
        response.setFcmToken(aluno.getFcmToken());
        response.setImageUrl(aluno.getImageUrl());

        return response;
    }

    @Override
    public void insereImagem(MultipartFile multipartFile, String userId) {
        String fileName = UUID.randomUUID() + "_" + multipartFile.getOriginalFilename();
        String bucket = "fiec-versionamento-thiago-46136"; // nome do bucket S3

        try {
            S3Client s3Client = S3Client.builder()
                    .region(Region.US_EAST_2)
                    .credentialsProvider(DefaultCredentialsProvider.builder().build())
                    .build();

            PutObjectRequest request = PutObjectRequest.builder()
                    .contentType(multipartFile.getContentType())
                    .key(fileName)
                    .bucket(bucket)
                    .build();

            s3Client.putObject(request,
                    RequestBody.fromInputStream(multipartFile.getInputStream(), multipartFile.getSize()));

            s3Client.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Envia mensagem para o Kafka com o id do aluno e o nome do arquivo
        // O Consumer vai ler isso, buscar o fcmToken do aluno e enviar o push
        kafkaProducer.sendMessage("mensagens", userId + "," + fileName);
    }
}