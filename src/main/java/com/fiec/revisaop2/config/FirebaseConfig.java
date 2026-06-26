package com.fiec.revisaop2.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    @Bean
    public FirebaseApp firebaseApp() throws IOException {

        // Lê a chave de dentro do projeto (src/main/resources)
        InputStream serviceAccount = getClass()
                .getClassLoader()
                .getResourceAsStream("my-farebase-key.json");

        if (serviceAccount == null) {
            throw new RuntimeException(
                    "Arquivo my-farebase-key.json não encontrado em src/main/resources"
            );
        }

        FirebaseOptions options = new FirebaseOptions.Builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .build();

        if (FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.initializeApp(options);
        }
        return FirebaseApp.getInstance();
    }
}