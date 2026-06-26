package com.fiec.revisaop2.features.eventos;

import com.fiec.revisaop2.config.FirebaseConfig;
import com.fiec.revisaop2.features.aluno.models.entities.Aluno;
import com.fiec.revisaop2.features.aluno.repositories.AlunoRepository;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.AllArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@AllArgsConstructor
public class KafkaConsumer {

    private final FirebaseConfig firebaseConfig;
    private final AlunoRepository alunoRepository;

    @KafkaListener(topics = "mensagens", groupId = "my-consumer-group")
    public void consumeEvent(String message) throws FirebaseMessagingException, IOException {

        // Aguarda 15 segundos antes de notificar (conforme aula)
        try {
            Thread.sleep(15000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // A mensagem vem no formato "userId,nomeDoArquivo"
        String[] partes = message.split(",", 2);
        String id       = partes[0];
        String imageUrl = partes[1];

        // Busca o aluno no banco para obter o fcmToken salvo
        Aluno aluno = alunoRepository
                .findById(Integer.valueOf(id))
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado com id: " + id));

        String fcmToken = aluno.getFcmToken();

        // Envia a notificação push via Firebase Cloud Messaging
        FirebaseMessaging firebaseMessaging = FirebaseMessaging.getInstance(firebaseConfig.firebaseApp());

        firebaseMessaging.send(Message.builder()
                .setToken(fcmToken)
                .setNotification(Notification.builder()
                        .setTitle("Sua imagem foi recebida!")
                        .setBody("Imagem \"" + imageUrl + "\" salva com sucesso.")
                        .build())
                .build());
    }
}