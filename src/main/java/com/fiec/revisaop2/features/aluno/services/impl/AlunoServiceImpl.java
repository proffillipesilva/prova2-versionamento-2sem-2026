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

import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AlunoServiceImpl implements AlunoService {

    private KafkaProducer kafkaProducer;

    private AlunoRepository alunoRepository;


    @Override
    public void registraAluno(RegisterAlunoDto registerAlunoDto) {
        alunoRepository.save(
                Aluno.builder()
                        .email(registerAlunoDto.getEmail())
                        .name(registerAlunoDto.getName())
                        .password(registerAlunoDto.getPassword())
                        .build()
        );
    }

    @Override
    public ResponseAlunoDto loginAluno(LoginAlunoDto loginAlunoDto) {
        Aluno aluno = alunoRepository.findByEmailAndPassword(loginAlunoDto.getEmail(), loginAlunoDto.getPassword()).orElseThrow();
        return ResponseAlunoDto.builder()
                .email(aluno.getEmail())
                .name(aluno.getName())
                .fcmToken(aluno.getFcmToken())
                .imageUrl(aluno.getImageUrl())
                .build();
    }

    @Override
    public void insereImagem(MultipartFile multipartFile, String userId) {
        String fileName = UUID.randomUUID() + "_" + multipartFile.getOriginalFilename();
        String bucket = "prova2";

        try{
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
        } catch (Exception e){
            e.printStackTrace();
        }

        kafkaProducer.sendMessage("mensagens", userId+","+fileName);



    }


}
