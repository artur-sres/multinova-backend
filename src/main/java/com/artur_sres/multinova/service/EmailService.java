package com.artur_sres.multinova.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final String provider;
    private final String apiKey;
    private final String from;
    private final RestClient brevo;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.email.provider:smtp}") String provider,
                        @Value("${app.email.brevo-api-key:}") String apiKey,
                        @Value("${app.email.from:}") String from) {
        this.mailSender = mailSender;
        this.provider = provider;
        this.apiKey = apiKey;
        this.from = from;
        if (!provider.equals("smtp") && !provider.equals("brevo")) {
            throw new IllegalArgumentException("Provedor de e-mail não reconhecido.");
        }
        if (provider.equals("brevo") && (apiKey.isBlank() || from.isBlank())) {
            throw new IllegalArgumentException("Configure BREVO_API_KEY e EMAIL_FROM para enviar e-mails.");
        }
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        var requestFactory = new JdkClientHttpRequestFactory(client);
        requestFactory.setReadTimeout(Duration.ofSeconds(15));
        this.brevo = RestClient.builder().baseUrl("https://api.brevo.com/v3").requestFactory(requestFactory).build();
    }

    public void sendVerificationCode(String email, String code) {
        send(email, "Confirme seu e-mail no MultiNova", "Olá!\n\nUse o código abaixo para confirmar seu e-mail no MultiNova:\n\n"
                + code + "\n\nO código é válido por 10 minutos e permite até 5 tentativas. "
                + "Se expirar ou for bloqueado, volte ao cadastro para solicitar outro.\n\n"
                + "Se você não solicitou este código, ignore este e-mail e não o compartilhe.");
    }

    public void sendPasswordResetCode(String email, String code) {
        send(email, "Redefinição de senha do MultiNova", "Olá!\n\nUse o código abaixo para criar uma nova senha no MultiNova:\n\n"
                + code + "\n\nO código é válido por 15 minutos e permite até 5 tentativas. "
                + "Se expirar ou for bloqueado, solicite outro na tela de recuperação.\n\n"
                + "Se você não solicitou este código, ignore este e-mail e não o compartilhe.");
    }

    private void send(String email, String subject, String text) {
        if (provider.equals("smtp")) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            return;
        }
        brevo.post().uri("/smtp/email").header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("sender", Map.of("name", "MultiNova", "email", from),
                        "to", List.of(Map.of("email", email)), "subject", subject, "textContent", text))
                .retrieve().toBodilessEntity();
    }
}
