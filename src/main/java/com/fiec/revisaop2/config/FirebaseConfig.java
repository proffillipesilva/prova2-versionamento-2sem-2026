package com.fiec.revisaop2.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    // Nome do arquivo de credenciais dentro de src/main/resources
    // ⚠️ Esse arquivo NÃO deve ser commitado no Git (ver .gitignore)
    private static final String FIREBASE_CREDENTIALS_FILE = "firebase-service-account.json";

    @Bean
    public FirebaseApp firebaseApp() throws IOException {
        try (InputStream serviceAccount =
                     new ClassPathResource(FIREBASE_CREDENTIALS_FILE).getInputStream()) {

            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            return FirebaseApp.initializeApp(options);
        }
    }

}
