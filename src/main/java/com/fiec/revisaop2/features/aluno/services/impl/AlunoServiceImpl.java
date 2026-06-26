package com.fiec.revisaop2.features.aluno.services.impl;

import com.fiec.revisaop2.features.aluno.models.dto.LoginAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.RegisterAlunoDto;
import com.fiec.revisaop2.features.aluno.models.dto.ResponseAlunoDto;
import com.fiec.revisaop2.features.aluno.models.entities.Aluno;
import com.fiec.revisaop2.features.aluno.repositories.AlunoRepository;
import com.fiec.revisaop2.features.aluno.services.AlunoService;
import com.fiec.revisaop2.features.eventos.KafkaProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.UUID;

@Service
public class AlunoServiceImpl implements AlunoService {

    private final AlunoRepository alunoRepository;
    private final KafkaProducer kafkaProducer;
    private final S3Client s3Client;

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    public AlunoServiceImpl(AlunoRepository alunoRepository,
                            KafkaProducer kafkaProducer,
                            S3Client s3Client) {
        this.alunoRepository = alunoRepository;
        this.kafkaProducer = kafkaProducer;
        this.s3Client = s3Client;
    }

    @Override
    public void registraAluno(RegisterAlunoDto registerAlunoDto) {
        Aluno aluno = new Aluno();
        aluno.setEmail(registerAlunoDto.getEmail());
        aluno.setPassword(registerAlunoDto.getPassword());
        aluno.setName(registerAlunoDto.getName());

        alunoRepository.save(aluno);
    }

    @Override
    public ResponseAlunoDto loginAluno(LoginAlunoDto loginAlunoDto) {
        Aluno aluno = alunoRepository.findByEmailAndPassword(loginAlunoDto.getEmail(), loginAlunoDto.getPassword())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos"));

        ResponseAlunoDto response = new ResponseAlunoDto();

        try {
            response.setId(Integer.parseInt(aluno.getId().toString()));
        } catch (NumberFormatException e) {
            try {
                java.util.UUID uuid = java.util.UUID.fromString(aluno.getId().toString());
                int idInteiro = (int) (uuid.getMostSignificantBits() & 0x7FFFFFFF);
                response.setId(idInteiro);
            } catch (IllegalArgumentException ex) {
                response.setId(Math.abs(aluno.getId().toString().hashCode()));
            }
        }

        return response;
    }

    @Override
    public void insereImagem(MultipartFile multipartFile, String userId) {
        String fileName = UUID.randomUUID() + "_" + multipartFile.getOriginalFilename();

        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .contentType(multipartFile.getContentType())
                    .key(fileName)
                    .bucket(this.bucket)
                    .build();
            S3Client s3Client = S3Client.builder().build();

            S3Client s3 = S3Client.builder()
                    .credentialsProvider(EnvironmentVariableCredentialsProvider.create())
                    .region(Region.US_EAST_1);



        } catch (Exception e) {
            throw new RuntimeException("Erro ao fazer upload da imagem no S3", e);
        }
    }
}