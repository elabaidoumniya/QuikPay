package oi.hamadeni.quikpay.service;

import jakarta.annotation.Resource;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Stateless
public class MailService {

//    @Resource(lookup = "java:jboss/mail/QuikPay")
    private Session mailSession;

    private static final String APP_BASE_URL = "http://localhost:8080/QuikPay-1.0-SNAPSHOT";

    @Asynchronous
    public void envoyerResetPassword(String destinataire,
                                     String nomComplet,
                                     String token) {
        String lien = APP_BASE_URL + "/reset-password.xhtml?token=" + token;
        String sujet = "QuikPay — Réinitialisation de votre mot de passe";
        String corps = buildResetPasswordHtml(nomComplet, lien);
        envoyer(destinataire, sujet, corps);
    }

    @Asynchronous
    public void envoyerInvitationRH(String destinataire,
                                    String nomEntreprise,
                                    String token,
                                    String appBaseUrl) {       // ← paramètre ajouté
        String lien = appBaseUrl + "/activation-rh.xhtml?token=" + token;
        String sujet = "QuikPay \u2014 Vous \u00eates invit\u00e9(e) \u00e0 rejoindre " + nomEntreprise;
        String corps = buildInvitationRHHtml(destinataire, nomEntreprise, lien);
        envoyer(destinataire, sujet, corps);
    }


    private void envoyer(String destinataire, String sujet, String corpsHtml) {
        try {
            MimeMessage message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress("noreply@quikpay.ma", "QuikPay"));
            message.setRecipient(Message.RecipientType.TO,
                    new InternetAddress(destinataire));
            message.setSubject(sujet, "UTF-8");
            message.setContent(corpsHtml, "text/html; charset=UTF-8");
            Transport.send(message);

        } catch (Exception e) {
            // En production : logger avec un framework de logs (SLF4J, etc.)
            System.err.println("[MailService] Erreur envoi email à "
                    + destinataire + " : " + e.getMessage());
            e.printStackTrace();
        }
    }


    private String buildResetPasswordHtml(String nomComplet, String lien) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'/></head><body " +
                "style='margin:0;padding:0;background:#0a0a0a;font-family:sans-serif;'>" +
                "<table width='100%' cellpadding='0' cellspacing='0' " +
                "style='background:#0a0a0a;padding:40px 0;'>" +
                "<tr><td align='center'>" +
                "<table width='560' cellpadding='0' cellspacing='0' " +
                "style='background:#111111;border-radius:16px;overflow:hidden;" +
                "border:1px solid rgba(201,168,76,0.2);'>" +

                // Header
                "<tr><td style='background:linear-gradient(135deg,#1a1200,#111111);" +
                "padding:32px 40px;text-align:center;border-bottom:2px solid #c9a84c;'>" +
                "<span style='font-family:Georgia,serif;font-size:28px;font-weight:700;" +
                "color:#c9a84c;letter-spacing:1px;'>Quik<span style='color:#fff;'>Pay</span></span>" +
                "</td></tr>" +

                // Corps
                "<tr><td style='padding:40px;'>" +
                "<h2 style='color:#fff;font-size:20px;font-weight:500;margin:0 0 16px;'>" +
                "Bonjour " + escapeHtml(nomComplet) + ",</h2>" +
                "<p style='color:#a8a89a;font-size:15px;line-height:1.7;margin:0 0 24px;'>" +
                "Vous avez demandé la réinitialisation de votre mot de passe QuikPay." +
                "</p>" +
                "<p style='color:#a8a89a;font-size:15px;line-height:1.7;margin:0 0 32px;'>" +
                "Cliquez sur le bouton ci-dessous pour créer un nouveau mot de passe. " +
                "Ce lien est valable <strong style='color:#e8c97a;'>30 minutes</strong>." +
                "</p>" +

                // Bouton
                "<div style='text-align:center;margin-bottom:32px;'>" +
                "<a href='" + lien + "' " +
                "style='display:inline-block;background:linear-gradient(135deg,#9a7a2e,#c9a84c);" +
                "color:#0a0a0a;text-decoration:none;font-weight:700;font-size:15px;" +
                "padding:14px 36px;border-radius:10px;letter-spacing:0.5px;'>Réinitialiser mon mot de passe</a>" +
                "</div>" +

                // Lien fallback
                "<p style='color:#5f5e5a;font-size:12px;line-height:1.6;margin:0 0 8px;'>" +
                "Si le bouton ne fonctionne pas, copiez ce lien dans votre navigateur :</p>" +
                "<p style='color:#c9a84c;font-size:12px;word-break:break-all;margin:0 0 32px;'>" +
                lien + "</p>" +

                // Avertissement
                "<div style='background:#1a1a1a;border-radius:8px;padding:16px;" +
                "border-left:3px solid rgba(201,168,76,0.4);'>" +
                "<p style='color:#888;font-size:12px;margin:0;line-height:1.6;'>" +
                "⚠ Si vous n'êtes pas à l'origine de cette demande, ignorez cet email. " +
                "Votre mot de passe restera inchangé.</p>" +
                "</div></td></tr>" +

                // Footer
                "<tr><td style='background:#0d0d0d;padding:20px 40px;text-align:center;" +
                "border-top:1px solid rgba(255,255,255,0.05);'>" +
                "<p style='color:#444;font-size:11px;margin:0;'>" +
                "© 2026 QuikPay — Tous droits réservés</p>" +
                "</td></tr>" +

                "</table></td></tr></table></body></html>";
    }

    private String buildInvitationRHHtml(String email, String nomEntreprise, String lien) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'/></head><body " +
                "style='margin:0;padding:0;background:#0a0a0a;font-family:sans-serif;'>" +
                "<table width='100%' cellpadding='0' cellspacing='0' " +
                "style='background:#0a0a0a;padding:40px 0;'>" +
                "<tr><td align='center'>" +
                "<table width='560' cellpadding='0' cellspacing='0' " +
                "style='background:#111111;border-radius:16px;overflow:hidden;" +
                "border:1px solid rgba(201,168,76,0.2);'>" +

                // Header
                "<tr><td style='background:linear-gradient(135deg,#1a1200,#111111);" +
                "padding:32px 40px;text-align:center;border-bottom:2px solid #c9a84c;'>" +
                "<span style='font-family:Georgia,serif;font-size:28px;font-weight:700;" +
                "color:#c9a84c;letter-spacing:1px;'>Quik<span style='color:#fff;'>Pay</span></span>" +
                "<p style='color:#a8a89a;font-size:13px;margin:8px 0 0;'>Invitation RH</p>" +
                "</td></tr>" +

                // Corps
                "<tr><td style='padding:40px;'>" +
                "<h2 style='color:#fff;font-size:20px;font-weight:500;margin:0 0 16px;'>" +
                "Vous êtes invité(e) à rejoindre QuikPay</h2>" +
                "<p style='color:#a8a89a;font-size:15px;line-height:1.7;margin:0 0 8px;'>" +
                "L'entreprise <strong style='color:#e8c97a;'>" +
                escapeHtml(nomEntreprise) + "</strong> vous invite à créer votre compte " +
                "Responsable RH sur la plateforme QuikPay.</p>" +
                "<p style='color:#a8a89a;font-size:15px;line-height:1.7;margin:0 0 32px;'>" +
                "Votre identifiant de connexion sera : " +
                "<strong style='color:#e8c97a;'>" + escapeHtml(email) + "</strong></p>" +

                // Bouton
                "<div style='text-align:center;margin-bottom:32px;'>" +
                "<a href='" + lien + "' " +
                "style='display:inline-block;background:linear-gradient(135deg,#9a7a2e,#c9a84c);" +
                "color:#0a0a0a;text-decoration:none;font-weight:700;font-size:15px;" +
                "padding:14px 36px;border-radius:10px;letter-spacing:0.5px;'>Activer mon compte</a>" +
                "</div>" +

                "<p style='color:#5f5e5a;font-size:12px;line-height:1.6;margin:0 0 8px;'>" +
                "Lien de secours :</p>" +
                "<p style='color:#c9a84c;font-size:12px;word-break:break-all;margin:0 0 32px;'>" +
                lien + "</p>" +

                "<div style='background:#1a1a1a;border-radius:8px;padding:16px;" +
                "border-left:3px solid rgba(26,188,156,0.4);'>" +
                "<p style='color:#888;font-size:12px;margin:0;line-height:1.6;'>" +
                "ℹ Ce lien d'activation est valable <strong style='color:#1abc9c;'>24 heures</strong>. " +
                "Si vous n'attendiez pas cet email, vous pouvez l'ignorer.</p>" +
                "</div></td></tr>" +

                "<tr><td style='background:#0d0d0d;padding:20px 40px;text-align:center;" +
                "border-top:1px solid rgba(255,255,255,0.05);'>" +
                "<p style='color:#444;font-size:11px;margin:0;'>© 2026 QuikPay — Tous droits réservés</p>" +
                "</td></tr>" +

                "</table></td></tr></table></body></html>";
    }

    /** Échappe les caractères HTML pour éviter l'injection dans les templates. */
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
}
