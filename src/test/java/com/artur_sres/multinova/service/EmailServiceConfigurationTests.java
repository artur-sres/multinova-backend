package com.artur_sres.multinova.service;

import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import static org.junit.jupiter.api.Assertions.*;

class EmailServiceConfigurationTests {
    static class CaptureMailSender extends JavaMailSenderImpl {
        SimpleMailMessage message;
        @Override public void send(SimpleMailMessage message) { this.message = message; }
    }

    @Test
    void smtpStillSendsCodeAndExpiry() {
        var sender = new CaptureMailSender();
        var service = new EmailService(sender, "smtp", "", "");
        service.sendVerificationCode("cliente@example.com", "ABCDE");
        assertArrayEquals(new String[]{"cliente@example.com"}, sender.message.getTo());
        assertTrue(sender.message.getText().contains("ABCDE"));
        assertTrue(sender.message.getText().contains("10 minutos"));
    }

    @Test
    void rejectsIncompleteOrUnknownEmailProvider() {
        var sender = new CaptureMailSender();
        assertThrows(IllegalArgumentException.class, () -> new EmailService(sender, "brevo", "", ""));
        assertThrows(IllegalArgumentException.class, () -> new EmailService(sender, "invalid", "", ""));
    }
}
