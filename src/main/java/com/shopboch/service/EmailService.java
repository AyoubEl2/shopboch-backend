// src/main/java/com/shopboch/service/EmailService.java
package com.shopboch.service;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Email newsletter avec code promo
    public void sendNewsletterPromoCode(String to) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");

            String promoCode = "NEWS20";

            String htmlContent = "<!DOCTYPE html>" +
                    "<html><head><style>" +
                    "body { font-family: Arial, sans-serif; }" +
                    ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                    ".header { background: linear-gradient(135deg, #667eea, #764ba2); color: white; padding: 30px; text-align: center; }" +
                    ".promo-code { background: #ff6b6b; color: white; font-size: 32px; font-weight: bold; padding: 15px; text-align: center; letter-spacing: 5px; }" +
                    "</style></head>" +
                    "<body>" +
                    "<div class='container'>" +
                    "<div class='header'>" +
                    "<h1>✨ ShopBoch ✨</h1>" +
                    "<p>Merci pour votre inscription à notre newsletter !</p>" +
                    "</div>" +
                    "<div style='padding: 30px; text-align: center;'>" +
                    "<h2>Voici votre code promo exclusif !</h2>" +
                    "<div class='promo-code'>" + promoCode + "</div>" +
                    "<p style='margin: 20px 0;'><strong>-20%</strong> sur votre première commande</p>" +
                    "<a href='http://localhost:5173' style='background:#667eea; color:white; padding:12px 30px; text-decoration:none; border-radius:50px; display:inline-block;'>Découvrir la boutique →</a>" +
                    "</div>" +
                    "</div>" +
                    "</body></html>";

            helper.setTo(to);
            helper.setSubject("🎁 Votre code promo -20% sur ShopBoch !");
            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("✅ Email newsletter envoyé à " + to);
        } catch (Exception e) {
            System.err.println("❌ Erreur envoi email: " + e.getMessage());
        }
    }

    // ✅ AJOUTER CETTE MÉTHODE POUR LA CONFIRMATION DE COMMANDE
    public void sendOrderConfirmation(String to, String prenom, String orderNumber, double total) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "utf-8");

            String htmlContent = "<!DOCTYPE html>" +
                    "<html><head><style>" +
                    "body { font-family: Arial, sans-serif; }" +
                    ".container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                    ".header { background: linear-gradient(135deg, #667eea, #764ba2); color: white; padding: 30px; text-align: center; }" +
                    ".btn { background: #667eea; color: white; padding: 12px 30px; text-decoration: none; border-radius: 50px; display: inline-block; }" +
                    "</style></head>" +
                    "<body>" +
                    "<div class='container'>" +
                    "<div class='header'>" +
                    "<h1>✨ Merci pour votre commande ! ✨</h1>" +
                    "</div>" +
                    "<div style='padding: 30px;'>" +
                    "<h2>Bonjour " + prenom + " !</h2>" +
                    "<p>Votre commande a bien été enregistrée.</p>" +
                    "<p><strong>📦 Numéro de commande :</strong> " + orderNumber + "</p>" +
                    "<p><strong>💰 Montant total :</strong> " + total + "€</p>" +
                    "<p>Vous serez notifié dès l'expédition de votre colis.</p>" +
                    "<a href='http://localhost:5173/mes-commandes' class='btn'>Suivre ma commande →</a>" +
                    "</div>" +
                    "<div style='text-align: center; padding: 20px; color: #999; font-size: 12px;'>" +
                    "<p>© 2025 ShopBoch - Tous droits réservés</p>" +
                    "</div>" +
                    "</div>" +
                    "</body></html>";

            helper.setTo(to);
            helper.setSubject("🛍️ Confirmation de votre commande ShopBoch");
            helper.setText(htmlContent, true);
            mailSender.send(message);

            System.out.println("✅ Email de confirmation envoyé à " + to);
        } catch (Exception e) {
            System.err.println("❌ Erreur envoi email confirmation: " + e.getMessage());
        }
    }
}