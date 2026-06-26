package com.fiec.revisaop2.features.aluno.services.impl;

import com.fiec.revisaop2.features.aluno.models.dto.LoginAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.RegisterAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.ResponseAlunoDto;
import com.fiec.revisaop2.features.aluno.models.entities.Aluno;
import com.fiec.revisaop2.features.aluno.repositories.AlunoRepository;
import com.fiec.revisaop2.features.aluno.services.AlunoService;
import lombok.AllArgsConstructor;
import com.fiec.revisaop2.features.eventos.KafkaProducer;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.UUID;

@Service
@AllArgsConstructor
public class AlunoServiceImpl implements AlunoService {

    private final AlunoRepository alunoRepository;
    private final KafkaProducer kafkaProducer;
    // O SEGREDO ESTÁ AQUI: O Spring vai injetar o cliente AWS configurado pelo application.yml automaticamente

    @Override
    public void registraAluno(RegisterAlunoDto registerAlunoDto) {
        Aluno aluno = new Aluno();
        aluno.setName(registerAlunoDto.getName());
        aluno.setEmail(registerAlunoDto.getEmail());
        aluno.setPassword(registerAlunoDto.getPassword());
        aluno.setFcmToken(registerAlunoDto.getFcmToken());

        alunoRepository.save(aluno);
    }

    @Override
    public ResponseAlunoDto loginAluno(LoginAlunoDto loginAlunoDto) {
        Aluno aluno = alunoRepository
                .findByEmailAndPassword(
                        loginAlunoDto.getEmail(),
                        loginAlunoDto.getPassword())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado ou senha inválida"));

        return new ResponseAlunoDto(
                aluno.getId(),
                aluno.getName(),
                aluno.getEmail()
        );
    }

    @Override
    public void insereImagem(MultipartFile multipartFile, String userId) {

        Aluno aluno = alunoRepository.findById(Integer.valueOf(userId))
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado para o ID fornecido"));

        String fileName = UUID.randomUUID() + "_" + multipartFile.getOriginalFilename();
        String bucket = "prova2";

        // Ajustado de us-east-2 para us-east-1 para bater com a região do seu application.yml
        String imageUrl = "https://" + bucket + ".s3.us-east-1.amazonaws.com/" + fileName;

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .contentType(multipartFile.getContentType())
                    .key(fileName)
                    .bucket(bucket)
                    .build();

            S3Client s3Client = S3Client.builder().build();

            S3Client s3 = S3Client.builder()
                    .credentialsProvider(EnvironmentVariableCredentialsProvider.create())
                    .region(Region.of(System.getenv("AWS_REGION")))
                    .build();

            // Envia o arquivo usando o s3Client injetado pelo Spring
            s3Client.putObject(
                    request,
                    RequestBody.fromInputStream(
                            multipartFile.getInputStream(),
                            multipartFile.getSize()
                    )
            );

            // Código envia para o Kafka normalmente
            kafkaProducer.sendMessage(
                    "mensagens",
                    userId + ";" + imageUrl
            );

            // Atualiza o link da imagem no banco de dados do aluno para o React conseguir ler
            aluno.setImageUrl(imageUrl);
            alunoRepository.save(aluno);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Falha ao processar e fazer upload da imagem: " + e.getMessage());
        }
    }
}