package com.patrickissl.springjwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.patrickissl.springjwt.config.exceptions.EmailSendingException;
import com.patrickissl.springjwt.models.dtos.EmailRequestDTO;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;

    @Async
    public void sendEmail(EmailRequestDTO emailRequest) {
        MimeMessage message = emailSender.createMimeMessage();
        try {
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(emailRequest.getTo().toArray(new String[0])); // Converte a lista para um array
            helper.setSubject(emailRequest.getSubject());
            helper.setText(emailRequest.getText(), true); // O segundo parâmetro indica que é HTML

            emailSender.send(message);
        } catch (MessagingException e) {
            throw new EmailSendingException("Falha ao enviar e-mail para: " + emailRequest.getTo(), e);
        }
    }

}
