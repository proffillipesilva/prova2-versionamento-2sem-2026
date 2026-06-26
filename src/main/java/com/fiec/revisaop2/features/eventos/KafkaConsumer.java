package com.fiec.revisaop2.features.eventos;

import com.fiec.revisaop2.config.FirebaseConfig;
import com.fiec.revisaop2.features.aluno.models.entities.Aluno;
import com.fiec.revisaop2.features.aluno.repositories.AlunoRepository;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@AllArgsConstructor
public class KafkaConsumer{

    private final FirebaseConfig firebaseConfig;
    private final AlunoRepository alunoRepository;

    @KafkaListener(topics = "mensagens", groupId = "my-consumer-group")
    public void consumeEvent(String message) throws FirebaseMessagingException, IOException {
        try {
            Thread.sleep(15000); //
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        String[] partes = message.split(",");
        if (partes.length < 2) {
            System.out.println("Mensagem do Kafka com formato inválido: " + message);
            return;
        }

        String userId = partes[0];
        String fileName = partes[1];


        Aluno aluno = alunoRepository.findById(Integer.parseInt(userId))
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado para envio de notificação. ID: " + userId));


        String fcmToken = aluno.getFcmToken();
        String imageUrl = "https://nome-do-seu-bucket.s3.amazonaws.com/" + fileName;


        if (fcmToken == null || fcmToken.isEmpty()) {
            System.out.println("Aluno " + aluno.getName() + " não possui fcmToken registrado.");
            return;
        }


        FirebaseMessaging msg = FirebaseMessaging.getInstance(firebaseConfig.firebaseApp());
        msg.send(Message.builder()
                .setToken(fcmToken)
                .setNotification(Notification.builder()
                        .setBody("Sua imagem foi processada: " + imageUrl)
                        .setTitle("Sua imagem")
                        .build())
                .build());

        System.out.println("Notificação enviada com sucesso para o aluno: " + aluno.getName());
    }
}
