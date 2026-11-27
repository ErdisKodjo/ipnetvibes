package com.ipnet.vibes.service.impl;

import com.ipnet.vibes.service.interfaces.Courrier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "spring.mail", name = "host")
public class CourrierSmtp implements Courrier {

    private final JavaMailSender courrier;
    private final String expediteur;

    public CourrierSmtp(JavaMailSender courrier, @Value("${spring.mail.username:noreply@ipnet.local}") String expediteur) {
        this.courrier = courrier;
        this.expediteur = expediteur;
    }

    @Override
    public void envoyer(String destinataire, String sujet, String corps) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(expediteur);
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(corps);
        courrier.send(message);
    }
}
