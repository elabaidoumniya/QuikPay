package oi.hamadeni.quikpay.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import oi.hamadeni.quikpay.dao.PasswordResetTokenDAO;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.PasswordResetToken;
import oi.hamadeni.quikpay.entity.Utilisateur;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Stateless
public class PasswordService {

    @EJB private PasswordResetTokenDAO tokenDAO;
    @EJB private UtilisateurDAO utilisateurDAO;
    @EJB private MailService mailService;

    public String hasher(String motDePasse) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(motDePasse.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            System.err.println("[PasswordService] SHA-256 indisponible : " + e.getMessage());
            return motDePasse;
        }
    }

    public boolean verifier(String motDePasseClair, String hashStocke) {
        if (motDePasseClair == null || hashStocke == null) return false;
        return hasher(motDePasseClair).equals(hashStocke);
    }

    public String genererToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[48];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // ⚠️ MÉTHODE MANQUANTE - À AJOUTER ⚠️
    public boolean demanderReset(String email, String appBaseUrl) {
        Utilisateur utilisateur = utilisateurDAO.findByEmail(email);

        // On ne révèle pas si l'email existe ou non (sécurité)
        if (utilisateur == null) {
            return true;
        }

        // Invalide les anciens tokens actifs
        tokenDAO.invalidateAllForUser(utilisateur.getId());

        // Crée le nouveau token
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(genererToken());
        resetToken.setUtilisateur(utilisateur);
        tokenDAO.save(resetToken);

        // Envoie l'email
        String nomComplet = utilisateur.getPrenom() + " " + utilisateur.getNom();
        mailService.envoyerResetPassword(utilisateur.getEmail(), nomComplet, resetToken.getToken());

        return true;
    }

    public boolean tokenValide(String tokenValue) {
        if (tokenValue == null || tokenValue.isBlank()) return false;
        try {
            PasswordResetToken token = tokenDAO.findByToken(tokenValue);
            if (token == null) return false;
            return token.isValide();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public PasswordResetToken trouverTokenValide(String tokenValue) {
        if (tokenValue == null || tokenValue.isBlank()) return null;
        try {
            PasswordResetToken token = tokenDAO.findByToken(tokenValue);
            return (token != null && token.isValide()) ? token : null;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean reinitialiserMotDePasse(String tokenValue, String nouveauMotDePasse) {
        PasswordResetToken token = trouverTokenValide(tokenValue);

        if (token == null) {
            return false;
        }

        if (!motDePasseValide(nouveauMotDePasse)) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères, " +
                            "une majuscule et un chiffre.");
        }

        Utilisateur utilisateur = token.getUtilisateur();
        utilisateur.setPassword(hasher(nouveauMotDePasse));
        utilisateurDAO.update(utilisateur);

        token.setUtilise(true);
        tokenDAO.update(token);

        return true;
    }

    public boolean motDePasseValide(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8) return false;
        boolean hasMaj = motDePasse.chars().anyMatch(Character::isUpperCase);
        boolean hasChiffre = motDePasse.chars().anyMatch(Character::isDigit);
        return hasMaj && hasChiffre;
    }

    public String messageErreurMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8)
            return "Le mot de passe doit contenir au moins 8 caractères.";
        if (motDePasse.chars().noneMatch(Character::isUpperCase))
            return "Le mot de passe doit contenir au moins une lettre majuscule.";
        if (motDePasse.chars().noneMatch(Character::isDigit))
            return "Le mot de passe doit contenir au moins un chiffre.";
        return null;
    }
}