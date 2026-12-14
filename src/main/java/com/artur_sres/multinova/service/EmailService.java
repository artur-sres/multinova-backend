package com.artur_sres.multinova.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationCode(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Confirme seu e-mail no MultiNova");
        message.setText("Olá!\n\nUse o código abaixo para confirmar seu e-mail no MultiNova:\n\n"
                + code + "\n\nO código é válido por 10 minutos e permite até 5 tentativas. "
                + "Se expirar ou for bloqueado, volte ao cadastro para solicitar outro.\n\n"
                + "Se você não solicitou este código, ignore este e-mail e não o compartilhe.");
        mailSender.send(message);
    }

    public void sendPasswordResetCode(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Redefinição de senha do MultiNova");
        message.setText("Olá!\n\nUse o código abaixo para criar uma nova senha no MultiNova:\n\n"
                + code + "\n\nO código é válido por 15 minutos e permite até 5 tentativas. "
                + "Se expirar ou for bloqueado, solicite outro na tela de recuperação.\n\n"
                + "Se você não solicitou este código, ignore este e-mail e não o compartilhe.");
        mailSender.send(message);
    }
}
