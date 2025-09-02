package com.example.backend_Vote.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;

    public void sendValidationEmail(String to, String validationToken, String nom, String prenom) {
        try {
            System.out.println("Tentative d'envoi d'email de validation à: " + to);
            System.out.println("Token de validation: " + validationToken);
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Validation de votre compte - Système de Vote");
            
            String validationUrl = "http://localhost:8080/api/auth/validate?token=" + validationToken;
            
            String emailContent = String.format(
                "Bonjour %s %s,\n\n" +
                "Merci de vous être inscrit sur notre système de vote.\n\n" +
                "Pour valider votre compte et pouvoir vous connecter, veuillez cliquer sur le lien suivant :\n\n" +
                "%s\n\n" +
                "Ce lien est valable pendant 24 heures.\n\n" +
                "Si vous n'avez pas créé de compte, ignorez cet email.\n\n" +
                "Cordialement,\n" +
                "L'équipe du système de vote",
                prenom, nom, validationUrl
            );
            
            message.setText(emailContent);
            
            System.out.println("Configuration email - Host: " + emailSender.toString());
            emailSender.send(message);
            System.out.println("Email envoyé avec succès à: " + to);
            
        } catch (Exception e) {
            System.err.println("Erreur détaillée lors de l'envoi d'email:");
            System.err.println("Destinataire: " + to);
            System.err.println("Message d'erreur: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public void sendPasswordResetEmail(String to, String resetToken, String nom, String prenom) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Réinitialisation de mot de passe - Système de Vote");
        
        String resetUrl = "http://localhost:8080/api/auth/reset-password?token=" + resetToken;
        
        String emailContent = String.format(
            "Bonjour %s %s,\n\n" +
            "Vous avez demandé la réinitialisation de votre mot de passe.\n\n" +
            "Pour définir un nouveau mot de passe, veuillez cliquer sur le lien suivant :\n\n" +
            "%s\n\n" +
            "Ce lien est valable pendant 1 heure.\n\n" +
            "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
            "Cordialement,\n" +
            "L'équipe du système de vote",
            prenom, nom, resetUrl
        );
        
        message.setText(emailContent);
        emailSender.send(message);
    }
}
